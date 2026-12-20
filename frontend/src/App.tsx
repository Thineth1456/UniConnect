import AdminVacanciesPage from './pages/AdminVacanciesPage'
import EmployerApplicationsPage from './pages/EmployerApplicationsPage'
import EmployerVacancyFormPage from './pages/EmployerVacancyFormPage'
import EmployerVacanciesPage from './pages/EmployerVacanciesPage'
import EmployerDashboardPage from './pages/EmployerDashboardPage'
import MyApplicationsPage from './pages/MyApplicationsPage'
import { RequireSession } from './components/RequireSession'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import EditProfilePage from './pages/EditProfilePage'
import LandingPage from './pages/LandingPage'
import ProfilePage from './pages/ProfilePage'
import { DashboardEntry } from './components/DashboardEntry'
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
        <Route path="/dashboard" element={<DashboardEntry />} />

        <Route
          path="/admin/vacancies"
          element={
            <RequireSession role="ADMIN">
              <AdminVacanciesPage />
            </RequireSession>
          }
        />

        <Route
          path="/employer/applications"
          element={
            <RequireSession role="EMPLOYER">
              <EmployerApplicationsPage />
            </RequireSession>
          }
        />

        <Route
          path="/employer/vacancies/new"
          element={
            <RequireSession role="EMPLOYER">
              <EmployerVacancyFormPage />
            </RequireSession>
          }
        />

        <Route
          path="/employer/vacancies/:id/edit"
          element={
            <RequireSession role="EMPLOYER">
              <EmployerVacancyFormPage />
            </RequireSession>
          }
        />

        <Route
          path="/employer/vacancies"
          element={
            <RequireSession role="EMPLOYER">
              <EmployerVacanciesPage />
            </RequireSession>
          }
        />

        <Route
          path="/employer/dashboard"
          element={
            <RequireSession role="EMPLOYER">
              <EmployerDashboardPage />
            </RequireSession>
          }
        />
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
