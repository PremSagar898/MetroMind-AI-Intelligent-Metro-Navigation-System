import { useState, useEffect } from 'react'
import { stationApi } from '../api/services'
import { Layout } from '../components/layout/Layout'
import { motion } from 'framer-motion'
import { Search, MapPin, ArrowRightLeft, AlertTriangle } from 'lucide-react'
import { Link } from 'react-router-dom'

const LINE_COLORS = {
  'Red Line':   'bg-red-100 text-red-700 border-red-200',
  'Blue Line':  'bg-blue-100 text-blue-700 border-blue-200',
  'Green Line': 'bg-green-100 text-green-700 border-green-200',
}
const LINE_DOT = {
  'Red Line':   'bg-red-500',
  'Blue Line':  'bg-blue-500',
  'Green Line': 'bg-green-500',
}

export default function StationsPage() {
  const [stations, setStations]   = useState([])
  const [filtered, setFiltered]   = useState([])
  const [query,    setQuery]      = useState('')
  const [lineFilter, setLine]     = useState('ALL')
  const [loading,  setLoading]    = useState(true)

  useEffect(() => {
    stationApi.getAll()
      .then(r => { setStations(r.data.data || []); setFiltered(r.data.data || []) })
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    let list = stations
    if (lineFilter !== 'ALL') list = list.filter(s => s.line?.name === lineFilter)
    if (query.trim())         list = list.filter(s => s.name.toLowerCase().includes(query.toLowerCase()))
    setFiltered(list)
  }, [query, lineFilter, stations])

  const lines = ['ALL', 'Red Line', 'Blue Line', 'Green Line']

  return (
    <Layout>
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
          <MapPin size={22} className="text-indigo-600" /> Station Explorer
        </h1>
        <p className="text-sm text-gray-500 mt-1">
          Browse all {stations.length} stations across Hyderabad Metro
        </p>
      </div>

      {/* Filters */}
      <div className="flex flex-col sm:flex-row gap-3 mb-6">
        <div className="relative flex-1">
          <Search size={16} className="absolute left-3 top-2.5 text-gray-400" />
          <input
            className="input pl-9"
            placeholder="Search station name..."
            value={query}
            onChange={e => setQuery(e.target.value)}
          />
        </div>
        <div className="flex gap-2">
          {lines.map(l => (
            <button key={l}
              onClick={() => setLine(l)}
              className={`px-3 py-2 rounded-lg text-xs font-medium border transition-colors ${
                lineFilter === l
                  ? 'bg-indigo-600 text-white border-indigo-600'
                  : 'bg-white text-gray-600 border-gray-200 hover:bg-gray-50'
              }`}>
              {l === 'ALL' ? 'All Lines' : l.replace(' Line', '')}
            </button>
          ))}
        </div>
      </div>

      {/* Count */}
      <p className="text-xs text-gray-400 mb-3">{filtered.length} stations</p>

      {/* Grid */}
      {loading ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {[...Array(12)].map((_, i) => (
            <div key={i} className="card h-20 animate-pulse bg-gray-100" />
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {filtered.map((s, i) => (
            <motion.div
              key={s.id}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.02 }}
              className="card hover:shadow-md transition-shadow"
            >
              <div className="flex items-start justify-between">
                <div className="flex items-start gap-2 flex-1">
                  <div className={`w-2.5 h-2.5 rounded-full mt-1.5 flex-shrink-0 ${LINE_DOT[s.line?.name] || 'bg-gray-400'}`} />
                  <div>
                    <p className="font-medium text-gray-900 text-sm">{s.name}</p>
                    <p className="text-xs text-gray-400 mt-0.5">{s.code}</p>
                  </div>
                </div>
                <div className="flex flex-col items-end gap-1">
                  <span className={`text-xs px-2 py-0.5 rounded-full border font-medium ${LINE_COLORS[s.line?.name] || 'bg-gray-50 text-gray-500 border-gray-200'}`}>
                    {s.line?.name?.replace(' Line', '')}
                  </span>
                  {s.isInterchange && (
                    <span className="text-xs text-orange-500 font-medium">⇄ Interchange</span>
                  )}
                </div>
              </div>

              {s.delayMinutes > 0 && (
                <div className="mt-2 flex items-center gap-1.5 text-xs text-red-600 bg-red-50 rounded-lg px-2 py-1">
                  <AlertTriangle size={11} />
                  {s.delayMinutes} min delay — {s.delayMessage}
                </div>
              )}

              <div className="mt-3 flex gap-2">
                <Link
                  to={`/routes?src=${s.id}`}
                  className="flex items-center gap-1 text-xs text-indigo-600 hover:underline"
                >
                  <ArrowRightLeft size={11} /> From here
                </Link>
                <Link
                  to={`/routes?dst=${s.id}`}
                  className="flex items-center gap-1 text-xs text-indigo-600 hover:underline"
                >
                  To here
                </Link>
              </div>
            </motion.div>
          ))}
        </div>
      )}

      {!loading && filtered.length === 0 && (
        <div className="text-center py-16 text-gray-400">
          <MapPin size={40} className="mx-auto mb-3 opacity-30" />
          <p>No stations match your search</p>
        </div>
      )}
    </Layout>
  )
}
