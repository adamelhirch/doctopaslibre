# MCD et MLD : DoctoPasLibre, sprint 1 (SCRUM-103)

Tiré du diagramme de classes validé [`docs/uml/DoctoPasLibre-sprint1`](../uml/DoctoPasLibre-sprint1.png) (le diagramme technique n'entre pas dans le MCD).
Couvre les 19 US du sprint actif Jira (SCRUM-5, 6, 8 à 16, 28 à 30, 35, 41 à 43, 101).

## Fichiers

| Fichier | Contenu |
|---|---|
| `mcd-sprint1.png` / `.svg` | MCD (16 entités, 9 associations, 2 spécialisations, aucun lien croisé) |
| `mcd-sprint1.mcd` | Source modifiable (texte Mocodo). Coller dans https://www.mocodo.net ou `pip install mocodo` puis `mocodo -i mcd-sprint1.mcd --flex 0` |

## Passage du diagramme de classes au MCD

- Toute classe persistée devient une entité, avec un identifiant `idXxx` (ajouté là où l'UML n'en avait pas : PolitiqueAnnulation, PlageHoraire).
- `Adresse` (embeddable) : ses 5 champs deviennent des attributs de PATIENT et de PROFESSIONNEL_SANTE.
- Énumérations (StatutRdv, OrientationDermato…) : simple attribut.
- Spécialisation dessinée seulement quand les sous-classes ont leurs propres liens : UTILISATEUR → PATIENT / PROFESSIONNEL_SANTE (XT : exclusive et totale), puis PROFESSIONNEL_SANTE → MEDECIN, LABORATOIRE, CABINET_INFIRMIER, PHARMACIE.
- Sous-classes sans lien propre remplacées par un attribut « type » + attributs facultatifs :
  - ABONNEMENT.`typeAbonnement` (SANTE_PLUS) ;
  - POLITIQUE_ANNULATION.`typePolitique` (SANS_PENALITE, PENALITE_FINANCIERE → `montantEuros`, BLOCAGE_RESERVATION → `joursBlocage`) ;
  - EXERCICE_SPECIALITE : la spécialité vient de CONCERNER ; `orientationDermato` (dermato), `capaciteMax` (kiné), `domainesChirurgie` (chirurgie) sont vides pour les autres.
- Rappel : les cardinalités Merise se lisent à l'inverse des multiplicités UML (UML Patient 1 — 0..* RendezVous = PATIENT 0,N — PRENDRE — 1,1 RENDEZ_VOUS).

## MLD (relationnel)

Clé primaire en **gras**, clé étrangère préfixée par #. Noms en snake_case comme les génère Spring/JPA.

- **utilisateur** (**id**, email UNIQUE, mot_de_passe_hache, nom, prenom, telephone, date_inscription, actif, role)
- **patient** (**#id** → utilisateur, date_naissance, rue, code_postal, ville, latitude, longitude)
- **professionnel_sante** (**#id** → utilisateur, numero_professionnel UNIQUE, rue, code_postal, ville, latitude, longitude, verifie)
- **medecin**, **laboratoire**, **cabinet_infirmier**, **pharmacie** (**#id** → professionnel_sante)
- **abonnement** (**id**, type, date_debut, date_fin, prix_euros, reference_paiement, #utilisateur_id)
- **consentement** (**id**, accepte, date_decision, version_texte, #patient_id)
- **politique_annulation** (**id**, type, delai_min_heures, texte, montant_euros NULL, jours_blocage NULL, #medecin_id UNIQUE)
- **specialite** (**id**, code UNIQUE, libelle)
- **exercice_specialite** (**id**, type, honoraires, duree_consultation_min, active, preferee, orientation_dermato NULL, capacite_max NULL, #medecin_id, #specialite_id) ; UNIQUE (medecin_id, specialite_id)
- **exercice_domaine_chirurgie** (**#exercice_id, domaine**) : l'attribut multivalué `domainesChirurgie`
- **plage_horaire** (**id**, jour, heure_debut, heure_fin, #exercice_id)
- **creneau** (**id**, debut, fin, capacite, #exercice_id)
- **rendez_vous** (**id**, motif, statut, date_creation, politique_acceptee, date_annulation, #patient_id, #creneau_id)

Règles :
- Association (0,N)–(1,1) : la clé de l'entité côté 0,N passe en clé étrangère NOT NULL côté 1,1.
- DEFINIR (0,1)–(1,1) : clé étrangère `medecin_id` **UNIQUE** dans politique_annulation (un médecin a au plus une politique).
- « nombre de RDV d'un créneau ≤ capacite » (1 sauf kiné) : contrainte vérifiée dans le service de réservation, pas dans le schéma.

## Héritage (choix JPA)

| Hiérarchie | Stratégie | Pourquoi |
|---|---|---|
| Utilisateur → Patient / ProfessionnelSante → Medecin, Laboratoire, CabinetInfirmier, Pharmacie | `JOINED` : une table par classe, clé primaire partagée, `role` = colonne discriminante | Les sous-classes ont leurs propres colonnes et leurs propres liens (RDV, exercices) |
| Abonnement → AbonnementSantePlus | `SINGLE_TABLE`, discriminant `type` | Sous-classe sans attribut |
| PolitiqueAnnulation → 3 politiques | `SINGLE_TABLE`, discriminant `type` | Un seul attribut propre par sous-classe |
| ExerciceSpecialite → 5 exercices | `SINGLE_TABLE`, discriminant `type` | Peu d'attributs propres, requêtes simples sur une table |

Phase 2 : nouvelle spécialité = une ligne dans `specialite` + une sous-classe Java (valeur de `type`) ; nouvel abonnement ou nouvelle politique = une valeur de `type`, sans nouvelle table ; laboratoire, infirmier et pharmacie ont déjà leur table pour recevoir leurs colonnes.
