import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { userApi } from '../api/services'
import { Layout } from '../components/layout/Layout'
import { motion } from 'framer-motion'
import { Map, Star, Clock, Bell, ArrowRight, Train } from 'lucide-react'
import toast from 'react-hot-toast'

function StatCard({ icon: Icon, label, value, color = 'indigo' }) {
  return (
    <div className="card flex items-center gap-4">
      <div className={`w-12 h-12 rounded-xl bg-${color}-50 flex items-center justify-center flex-shrink-0`}>
        <Icon size={22} className={`text-${color}-600`} />
      </div>
      <div>
        <p className="text-2xl font-bold text-gray-900">{value}</p>
        <p className="text-sm text-gray-500">{label}</p>
      </div>
    </div>
  )
}

export default function DashboardPage() {
  const { user }           = useAuth()
  const [trips, setTrips]  = useState([])
  const [favs,  setFavs]   = useState([])
  const [unread, setUnread]= useState(0)

  useEffect(() => {
    Promise.all([
      userApi.trips().catch(() => ({ data: { data: [] } })),
      userApi.favorites().catch(() => ({ data: { data: [] } })),
      userApi.unreadCount().catch(() => ({ data: { data: 0 } }))
    ]).then(([t, f, u]) => {
      setTrips(t.data.data?.slice(0,5) || [])
      setFavs(f.data.data?.slice(0,4) || [])
      setUnread(u.data.data || 0)
    })
  }, [])

  const removeFavorite = async (id) => {
    try {
      await userApi.deleteFavorite(id)
      setFavs(p => p.filter(f => f.id !== id))
      toast.success('Favorite removed')
    } catch { toast.error('Failed') }
  }

  const congestionClass = (level) => ({
    LOW: 'badge-low', MEDIUM: 'badge-medium', HIGH: 'badge-high'
  })[level] || 'badge-low'

  return (
    <Layout>
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-gray-900">
          Good {new Date().getHours() < 12 ? 'morning' : 'evening'}, {user?.name?.split(' ')[0]} 👋
        </h1>
        <p className="text-gray-500 text-sm mt-1">Your metro travel at a glance</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
        <StatCard icon={Train}  label="Total Trips"    value={trips.length || 0}   color="indigo" />
        <StatCard icon={Star}   label="Saved Routes"   value={favs.length || 0}    color="yellow" />
        <StatCard icon={Bell}   label="Unread Alerts"  value={unread}              color="red" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Favorites */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-semibold text-gray-900 flex items-center gap-2">
              <Star size={16} className="text-yellow-500" /> Saved Routes
            </h2>
            <Link to="/routes" className="text-xs text-indigo-600 hover:underline flex items-center gap-1">
              Find new <ArrowRight size={12}/>
            </Link>
          </div>
          {favs.length === 0 ? (
            <div className="text-center py-8 text-gray-400">
              <Star size={32} className="mx-auto mb-2 opacity-30"/>
              <p className="text-sm">No saved routes yet</p>
              <Link to="/routes" className="text-indigo-600 text-sm hover:underline mt-1 block">Find a route →</Link>
            </div>
          ) : (
            <div className="space-y-2">
              {favs.map(fav => (
                <div key={fav.id} className="flex items-center justify-between p-3 rounded-xl bg-gray-50 hover:bg-gray-100 transition-colors">
                  <div>
                    <p className="text-sm font-medium text-gray-900">
                      {fav.sourceStation?.name} → {fav.destStation?.name}
                    </p>
                    {fav.label && <p className="text-xs text-gray-400">{fav.label}</p>}
                  </div>
                  <div className="flex gap-2 items-center">
                    <Link to={`/routes?src=${fav.sourceStation?.id}&dst=${fav.destStation?.id}`}
                      className="text-xs text-indigo-600 hover:underline">Go</Link>
                    <button onClick={() => removeFavorite(fav.id)}
                      className="text-xs text-red-400 hover:text-red-600">✕</button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Recent Trips */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-semibold text-gray-900 flex items-center gap-2">
              <Clock size={16} className="text-indigo-500"/> Recent Trips
            </h2>
            <Link to="/history" className="text-xs text-indigo-600 hover:underline flex items-center gap-1">
              View all <ArrowRight size={12}/>
            </Link>
          </div>
          {trips.length === 0 ? (
            <div className="text-center py-8 text-gray-400">
              <Train size={32} className="mx-auto mb-2 opacity-30"/>
              <p className="text-sm">No trips yet</p>
            </div>
          ) : (
            <div className="space-y-2">
              {trips.map(trip => (
                <div key={trip.id} className="flex items-center justify-between p-3 rounded-xl bg-gray-50">
                  <div>
                    <p className="text-sm font-medium text-gray-900">
                      {trip.sourceStation?.name} → {trip.destinationStation?.name}
                    </p>
                    <p className="text-xs text-gray-400">
                      {new Date(trip.tripTime).toLocaleString('en-IN', { dateStyle:'short', timeStyle:'short' })}
                      {' · '}₹{trip.fareCharged}
                    </p>
                  </div>
                  <span className={congestionClass(trip.congestionLevel)}>
                    {trip.congestionLevel}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </Layout>
  )
}
