const currentYear = new Date().getFullYear()

export function Footer() {
  return (
    <footer className="footer">
      <div className="container footer__inner">
        <p>
          <strong>UniConnect</strong> &middot; A University of Kelaniya final year project
        </p>
        <p>&copy; {currentYear} UniConnect</p>
      </div>
    </footer>
  )
}
