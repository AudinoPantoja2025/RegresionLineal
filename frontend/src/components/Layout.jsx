import Navbar from './Navbar';
import '../App.css';

export default function Layout({ children }) {
  return (
    <div className="app-layout">
      <Navbar />
      <main className="main-content">{children}</main>
      <footer className="footer">
        <p>
          Regresion &copy; {new Date().getFullYear()} &mdash; Persistencia
          Poliglota (Cassandra, MongoDB, MySQL)
        </p>
      </footer>
    </div>
  );
}
