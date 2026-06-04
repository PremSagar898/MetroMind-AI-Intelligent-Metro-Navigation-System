import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { Train, Bell, User, LogOut, LayoutDashboard, Map, Settings, MapPin, Clock } from 'lucide-react'
import { useState, useEffect } from 'react'
import { userApi } from '../../api/services'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const [unread, setUnread] = useState(0)
  const [open, setOpen] = useState(false)

  useEffect(() => {
    if (user) {
      userApi.unreadCount().then(r => setUnread(r.data.data || 0)).catch(() => {})
    }
  }, [user, pathname])

  const handleLogout = async () => { await logout(); navigate('/') }

  const publicLinks = [
    { to: '/routes',   label: 'Find Route', icon: Map },
    { to: '/stations', label: 'Stations',   icon: MapPin },
  ]
  const authLinks = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/routes',    label: 'Find Route', icon: Map },
    { to: '/stations',  label: 'Stations',   icon: MapPin },
    { to: '/history',   label: 'History',    icon: Clock },
    ...(user?.role === 'ADMIN' ? [{ to: '/admin', label: 'Admin', icon: Settings }] : []),
  ]
  const links = user ? authLinks : publicLinks

  return (
    <nav className="bg-white border-b border-gray-100 sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 h-16 flex items-center justify-between">
        <Link to={user ? '/dashboard' : '/'} className="flex items-center gap-2 font-bold text-indigo-600 text-lg">
          <Train size={22} /> MetroMind AI
        </Link>

        {/* Desktop */}
        <div className="hidden md:flex items-center gap-1">
          {links.map(({ to, label, icon: Icon }) => (
            <Link key={to} to={to}
              className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors ${
                pathname.startsWith(to)
                  ? 'bg-indigo-50 text-indigo-600'
                  : 'text-gray-600 hover:bg-gray-50'
              }`}>
              <Icon size={15} />{label}
            </Link>
          ))}

          {user ? (
            <div className="flex items-center gap-1 ml-2">
              <Link to="/notifications"
                className="relative p-2 rounded-lg hover:bg-gray-50 text-gray-500">
                <Bell size={18} />
                {unread > 0 && (
                  <span className="absolute -top-0.5 -right-0.5 w-4 h-4 bg-red-500 text-white text-[9px] rounded-full flex items-center justify-center font-bold">
                    {unread > 9 ? '9+' : unread}
                  </span>
                )}
              </Link>
              <Link to="/profile"
                className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm text-gray-600 hover:bg-gray-50 transition-colors">
                <User size={15} />{user.name.split(' ')[0]}
              </Link>
              <button onClick={handleLogout}
                className="p-2 rounded-lg text-gray-400 hover:bg-red-50 hover:text-red-500 transition-colors">
                <LogOut size={16} />
              </button>
            </div>
          ) : (
            <div className="flex items-center gap-2 ml-2">
              <Link to="/login"    className="btn-secondary text-sm py-1.5 px-4">Login</Link>
              <Link to="/register" className="btn-primary  text-sm py-1.5 px-4">Sign up</Link>
            </div>
          )}
        </div>

        {/* Mobile hamburger */}
        <button className="md:hidden p-2 rounded-lg text-gray-500 hover:bg-gray-50"
          onClick={() => setOpen(p => !p)}>
          <div className="space-y-1">
            <span className="block w-5 h-0.5 bg-gray-600" />
            <span className="block w-5 h-0.5 bg-gray-600" />
            <span className="block w-5 h-0.5 bg-gray-600" />
          </div>
        </button>
      </div>

      {/* Mobile menu */}
      {open && (
        <div className="md:hidden border-t border-gray-100 bg-white px-4 py-3 space-y-1">
          {links.map(({ to, label, icon: Icon }) => (
            <Link key={to} to={to} onClick={() => setOpen(false)}
              className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-50">
              <Icon size={16} />{label}
            </Link>
          ))}
          {user ? (
            <>
              <Link to="/notifications" onClick={() => setOpen(false)}
                className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-50">
                <Bell size={16} /> Notifications {unread > 0 && <span className="ml-auto badge-high">{unread}</span>}
              </Link>
              <Link to="/profile" onClick={() => setOpen(false)}
                className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-50">
                <User size={16} /> Profile
              </Link>
              <button onClick={() => { setOpen(false); handleLogout() }}
                className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-red-500 hover:bg-red-50 w-full">
                <LogOut size={16} /> Sign out
              </button>
            </>
          ) : (
            <div className="flex gap-2 pt-2">
              <Link to="/login"    onClick={() => setOpen(false)} className="btn-secondary flex-1 text-center text-sm">Login</Link>
              <Link to="/register" onClick={() => setOpen(false)} className="btn-primary  flex-1 text-center text-sm">Sign up</Link>
            </div>
          )}
        </div>
      )}
    </nav>
  )
}
