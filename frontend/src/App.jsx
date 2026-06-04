import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { ProtectedRoute } from './components/layout/Layout'

import LandingPage       from './pages/LandingPage'
import LoginPage         from './pages/LoginPage'
import RegisterPage      from './pages/RegisterPage'
import DashboardPage     from './pages/DashboardPage'
import RoutesPage        from './pages/RoutesPage'
import HistoryPage       from './pages/HistoryPage'
import NotificationsPage from './pages/NotificationsPage'
import AdminPage         from './pages/AdminPage'
import StationsPage      from './pages/StationsPage'
import ProfilePage       from './pages/ProfilePage'

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/"         element={<LandingPage/>} />
        <Route path="/login"    element={<LoginPage/>} />
        <Route path="/register" element={<RegisterPage/>} />
        <Route path="/routes"   element={<RoutesPage/>} />
        <Route path="/stations" element={<StationsPage/>} />

        <Route path="/dashboard" element={
          <ProtectedRoute><DashboardPage/></ProtectedRoute>
        }/>
        <Route path="/history" element={
          <ProtectedRoute><HistoryPage/></ProtectedRoute>
        }/>
        <Route path="/notifications" element={
          <ProtectedRoute><NotificationsPage/></ProtectedRoute>
        }/>
        <Route path="/profile" element={
          <ProtectedRoute><ProfilePage/></ProtectedRoute>
        }/>
        <Route path="/admin" element={
          <ProtectedRoute adminOnly><AdminPage/></ProtectedRoute>
        }/>

        <Route path="*" element={<Navigate to="/" replace/>} />
      </Routes>
    </AuthProvider>
  )
}
