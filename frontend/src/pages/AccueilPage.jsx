import { useEffect, useState } from 'react'
import { api } from '../api.js'

// Page d'accueil provisoire : vérifie que le front joint le back et la base.
export default function AccueilPage() {
  const [etat, setEtat] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    api.get('/api/sante')
      .then(setEtat)
      .catch((e) => setErreur(e.donnees?.erreur ?? e.message))
  }, [])

  return (
    <section>
      <h1>DoctoPasLibre</h1>
      <p>Prenez rendez-vous avec un médecin près de chez vous.</p>
      <div className="etat">
        <h2>État du système</h2>
        {!etat && !erreur && <p>Vérification…</p>}
        {etat && (
          <ul>
            <li>API : <strong className="ok">{etat.api}</strong></li>
            <li>Base de données : <strong className={etat.baseDeDonnees === 'OK' ? 'ok' : 'ko'}>{etat.baseDeDonnees}</strong></li>
          </ul>
        )}
        {erreur && <p className="ko">API injoignable ou base KO : {erreur}</p>}
      </div>
    </section>
  )
}
