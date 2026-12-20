import MyApplicationsPage from './pages/MyApplicationsPage'
import { RequireSession } from './components/RequireSession'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import EditProfilePage from './pages/EditProfilePage'
import LandingPage from './pages/LandingPage'
import ProfilePage from './pages/ProfilePage'
import StudentDashboardPage from './pages/StudentDashboardPage'
import TimetablePage from './pages/TimetablePage'
import VacanciesPage from './pages/VacanciesPage'
import RegisterPage from './pages/auth/RegisterPage'
import AlumnusSignUpPage from './pages/auth/AlumnusSignUpPage'
import EmployerSignUpPage from './pages/auth/EmployerSignUpPage'
import LecturerSignUpPage from './pages/auth/LecturerSignUpPage'
import SignInPage from './pages/auth/SignInPage'
import StudentSignUpPage from './pages/auth/StudentSignUpPage'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<SignInPage />} />
        <Route path="/signin" element={<Navigate to="/login" replace />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/register/student" element={<StudentSignUpPage />} />
        <Route path="/register/alumnus" element={<AlumnusSignUpPage />} />
        <Route path="/register/employer" element={<EmployerSignUpPage />} />
        <Route path="/register/lecturer" element={<LecturerSignUpPage />} />
        <Route path="/dashboard" element={<StudentDashboardPage />} />
        <Route
          path="/vacancies"
          element={
            <RequireSession>
              <VacanciesPage />
            </RequireSession>
          }
        />
        <Route
          path="/applications"
          element={
            <RequireSession role="STUDENT">
              <MyApplicationsPage />
            </RequireSession>
          }
        />
        <Route path="/timetable" element={<TimetablePage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/profile/edit" element={<EditProfilePage />} />
        <Route path="/signup" element={<Navigate to="/register" replace />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
