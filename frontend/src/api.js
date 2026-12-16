// Client de l'API Spring Boot. Toutes les pages passent par ici.
// credentials: 'include' envoie le cookie de session (connexion) au back.
export const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export async function appelApi(chemin, options = {}) {
  const reponse = await fetch(`${API_URL}${chemin}`, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  })
  const texte = await reponse.text()
  const donnees = texte ? JSON.parse(texte) : null
  if (!reponse.ok) {
    const erreur = new Error(donnees?.message ?? `Erreur ${reponse.status}`)
    erreur.status = reponse.status
    erreur.donnees = donnees
    throw erreur
  }
  return donnees
}

export const api = {
  get: (chemin) => appelApi(chemin),
  post: (chemin, corps) => appelApi(chemin, { method: 'POST', body: JSON.stringify(corps) }),
  put: (chemin, corps) => appelApi(chemin, { method: 'PUT', body: JSON.stringify(corps) }),
  delete: (chemin) => appelApi(chemin, { method: 'DELETE' }),
}
