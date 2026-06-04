import { useState, useEffect } from 'react'
import { userApi } from '../api/services'
import { Layout } from '../components/layout/Layout'
import { Clock, Train, IndianRupee } from 'lucide-react'
import toast from 'react-hot-toast'

const BADGE = { LOW:'badge-low', MEDIUM:'badge-medium', HIGH:'badge-high' }

export default function HistoryPage() {
  const [trips, setTrips]   = useState([])
  const [page,  setPage]    = useState(0)
  const [loading, setLoading] = useState(false)
  const [hasMore, setHasMore] = useState(true)

  const load = async (p = 0) => {
    setLoading(true)
    try {
      const res = await userApi.trips(p)
      const data = res.data.data || []
      setTrips(prev => p === 0 ? data : [...prev, ...data])
      setHasMore(data.length === 10)
    } catch { toast.error('Failed to load history') }
    finally { setLoading(false) }
  }

  useEffect(() => { load(0) }, [])

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
          <Clock size={22} className="text-indigo-600"/> Travel History
        </h1>

        {trips.length === 0 && !loading ? (
          <div className="card text-center py-12 text-gray-400">
            <Train size={40} className="mx-auto mb-3 opacity-30"/>
            <p>No trips yet. Use the route finder to start exploring!</p>
          </div>
        ) : (
          <div className="space-y-3">
            {trips.map(trip => (
              <div key={trip.id} className="card hover:shadow-md transition-shadow">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <p className="font-medium text-gray-900">
                      {trip.sourceStation?.name}
                      <span className="text-gray-400 mx-2">→</span>
                      {trip.destinationStation?.name}
                    </p>
                    <p className="text-sm text-gray-500 mt-1">
                      {new Date(trip.tripTime).toLocaleString('en-IN', { dateStyle:'medium', timeStyle:'short' })}
                    </p>
                    <p className="text-xs text-gray-400 mt-1 font-mono">{trip.pathTaken}</p>
                  </div>
                  <div className="text-right ml-4 flex-shrink-0 space-y-1">
                    <div className="flex items-center gap-1 text-sm font-medium text-gray-700">
                      <IndianRupee size={14}/>{trip.fareCharged}
                    </div>
                    <div className="text-xs text-gray-400">{trip.durationMinutes} min</div>
                    <span className={BADGE[trip.congestionLevel] || 'badge-low'}>
                      {trip.congestionLevel}
                    </span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        {hasMore && !loading && trips.length > 0 && (
          <button onClick={() => { const np = page+1; setPage(np); load(np); }}
            className="btn-secondary w-full mt-4">Load more</button>
        )}
        {loading && <div className="text-center py-4 text-gray-400 text-sm">Loading...</div>}
      </div>
    </Layout>
  )
}
