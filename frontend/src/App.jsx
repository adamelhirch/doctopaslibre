import { Route, Routes } from 'react-router'
import Entete from './composants/Entete.jsx'
import AccueilPage from './pages/AccueilPage.jsx'
import PageIntrouvable from './pages/PageIntrouvable.jsx'

// Chaque US ajoute ici la route de son écran, ex. <Route path="/inscription" element={<InscriptionPage />} />
export default function App() {
  return (
    <>
      <Entete />
      <main>
        <Routes>
          <Route path="/" element={<AccueilPage />} />
          <Route path="*" element={<PageIntrouvable />} />
        </Routes>
      </main>
    </>
  )
}
