import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { stationApi, routeApi, userApi } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { Layout } from '../components/layout/Layout'
import { motion, AnimatePresence } from 'framer-motion'
import { Search, ArrowRightLeft, Star, AlertTriangle, Clock, IndianRupee, Train } from 'lucide-react'
import toast from 'react-hot-toast'

const CONGESTION_COLORS = { LOW:'text-green-600 bg-green-50', MEDIUM:'text-yellow-600 bg-yellow-50', HIGH:'text-red-600 bg-red-50' }
const LINE_COLORS = { '#E53935':'bg-red-500', '#1E88E5':'bg-blue-500', '#43A047':'bg-green-500' }

export default function RoutesPage() {
  const [searchParams]        = useSearchParams()
  const { user }              = useAuth()
  const [stations, setStations] = useState([])
  const [src,  setSrc]          = useState(searchParams.get('src') || '')
  const [dst,  setDst]          = useState(searchParams.get('dst') || '')
  const [result, setResult]     = useState(null)
  const [loading, setLoading]   = useState(false)
  const [saving, setSaving]     = useState(false)

  useEffect(() => {
    stationApi.getAll().then(r => setStations(r.data.data || []))
  }, [])

  const swap = () => { const t = src; setSrc(dst); setDst(t) }

  const search = async (e) => {
    e.preventDefault()
    if (!src || !dst) return toast.error('Select both stations')
    if (src === dst)  return toast.error('Source and destination must be different')
    setLoading(true); setResult(null)
    try {
      const res = await routeApi.search({
        sourceStationId: parseInt(src),
        destinationStationId: parseInt(dst)
      })
      setResult(res.data.data)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Route search failed')
    } finally { setLoading(false) }
  }

  const saveFavorite = async () => {
    if (!user) return toast.error('Login to save favorites')
    setSaving(true)
    try {
      await userApi.addFavorite({
        sourceStationId: parseInt(src),
        destStationId: parseInt(dst),
        label: `${stations.find(s=>s.id==src)?.name} → ${stations.find(s=>s.id==dst)?.name}`
      })
      toast.success('Route saved to favorites!')
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not save')
    } finally { setSaving(false) }
  }

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">Find Route</h1>

        {/* Search Form */}
        <div className="card mb-6">
          <form onSubmit={search} className="space-y-3">
            <div className="flex gap-3 items-center">
              <div className="flex-1 space-y-3">
                <div>
                  <label className="block text-xs font-medium text-gray-500 mb-1">From</label>
                  <select className="input" value={src} onChange={e => setSrc(e.target.value)} required>
                    <option value="">Select station...</option>
                    {stations.map(s => (
                      <option key={s.id} value={s.id}>{s.name} ({s.line?.name})</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-gray-500 mb-1">To</label>
                  <select className="input" value={dst} onChange={e => setDst(e.target.value)} required>
                    <option value="">Select station...</option>
                    {stations.map(s => (
                      <option key={s.id} value={s.id}>{s.name} ({s.line?.name})</option>
                    ))}
                  </select>
                </div>
              </div>
              <button type="button" onClick={swap}
                className="p-2 rounded-full border border-gray-200 hover:bg-gray-50 text-gray-400 self-center mt-2">
                <ArrowRightLeft size={16}/>
              </button>
            </div>
            <button type="submit" disabled={loading} className="btn-primary w-full flex items-center justify-center gap-2">
              <Search size={16}/> {loading ? 'Finding route...' : 'Find Smartest Route'}
            </button>
          </form>
        </div>

        {/* Results */}
        <AnimatePresence>
          {result && (
            <motion.div initial={{ opacity:0, y:20 }} animate={{ opacity:1, y:0 }}>
              {/* Summary Cards */}
              <div className="grid grid-cols-3 gap-3 mb-4">
                <div className="card text-center py-3 px-2">
                  <Clock size={16} className="mx-auto text-indigo-400 mb-1"/>
                  <p className="text-xl font-bold text-gray-900">{result.totalMinutes}</p>
                  <p className="text-xs text-gray-500">minutes</p>
                </div>
                <div className="card text-center py-3 px-2">
                  <IndianRupee size={16} className="mx-auto text-green-500 mb-1"/>
                  <p className="text-xl font-bold text-gray-900">{result.totalFare}</p>
                  <p className="text-xs text-gray-500">fare</p>
                </div>
                <div className="card text-center py-3 px-2">
                  <Train size={16} className="mx-auto text-blue-400 mb-1"/>
                  <p className="text-xl font-bold text-gray-900">{result.totalStops}</p>
                  <p className="text-xs text-gray-500">stops</p>
                </div>
              </div>

              {/* ML Insights */}
              <div className="card mb-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <span className={`px-2 py-0.5 rounded-full text-xs font-medium ${CONGESTION_COLORS[result.congestionLevel] || 'text-gray-600 bg-gray-50'}`}>
                      {result.congestionLevel} congestion
                    </span>
                    <span className="text-xs text-gray-500">
                      {Math.round(result.delayProbability * 100)}% delay chance
                    </span>
                  </div>
                  {result.interchanges > 0 && (
                    <span className="text-xs text-orange-600 bg-orange-50 px-2 py-0.5 rounded-full">
                      {result.interchanges} interchange{result.interchanges > 1 ? 's' : ''}
                    </span>
                  )}
                </div>
                {result.advice && (
                  <div className="mt-2 flex items-start gap-2 text-xs text-gray-600 bg-amber-50 rounded-lg p-2">
                    <AlertTriangle size={12} className="text-amber-500 flex-shrink-0 mt-0.5"/>
                    {result.advice}
                  </div>
                )}
              </div>

              {/* Step by step */}
              <div className="card">
                <div className="flex items-center justify-between mb-4">
                  <h3 className="font-semibold text-gray-900">Route Details</h3>
                  {user && (
                    <button onClick={saveFavorite} disabled={saving}
                      className="flex items-center gap-1 text-xs text-indigo-600 hover:underline">
                      <Star size={12}/> {saving ? 'Saving...' : 'Save route'}
                    </button>
                  )}
                </div>
                <div className="space-y-0">
                  {result.steps?.map((step, i) => (
                    <div key={i} className="flex gap-3">
                      <div className="flex flex-col items-center">
                        <div className={`w-3 h-3 rounded-full flex-shrink-0 mt-1 ${LINE_COLORS[step.lineColor] || 'bg-gray-400'}`}/>
                        {i < result.steps.length - 1 && (
                          <div className={`w-0.5 flex-1 min-h-[24px] ${LINE_COLORS[step.lineColor] || 'bg-gray-300'}`}/>
                        )}
                      </div>
                      <div className={`pb-4 flex-1 ${i === result.steps.length - 1 ? 'pb-0' : ''}`}>
                        <div className="flex items-center justify-between">
                          <div>
                            <p className={`text-sm font-medium ${i === 0 || i === result.steps.length-1 ? 'text-gray-900' : 'text-gray-700'}`}>
                              {step.stationName}
                              {step.interchange && <span className="ml-2 text-xs text-orange-500 font-medium">↔ Interchange</span>}
                            </p>
                            <p className="text-xs text-gray-400">{step.lineName} · {step.stationCode}</p>
                          </div>
                          <div className="text-right">
                            <p className="text-xs text-gray-500">{step.minutesFromStart} min</p>
                            <p className="text-xs text-gray-400">₹{step.fareToHere}</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </div>
    </Layout>
  )
}
