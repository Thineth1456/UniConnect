import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import LandingPage from './pages/LandingPage'
import RegisterPage from './pages/auth/RegisterPage'
import AlumnusSignUpPage from './pages/auth/AlumnusSignUpPage'
import StudentSignUpPage from './pages/auth/StudentSignUpPage'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/register/student" element={<StudentSignUpPage />} />
        <Route path="/register/alumnus" element={<AlumnusSignUpPage />} />
        <Route path="/signup" element={<Navigate to="/register" replace />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
