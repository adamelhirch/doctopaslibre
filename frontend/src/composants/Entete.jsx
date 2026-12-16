import { Link } from 'react-router'

export default function Entete() {
  return (
    <header className="entete">
      <Link to="/" className="logo">DoctoPasLibre</Link>
    </header>
  )
}
