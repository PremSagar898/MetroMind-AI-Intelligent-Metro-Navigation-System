import { useState, useEffect } from 'react'
import { adminApi } from '../api/services'
import { Layout } from '../components/layout/Layout'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts'
import { motion } from 'framer-motion'
import { Users, Train, AlertTriangle, BarChart2, Bell, Shield } from 'lucide-react'
import toast from 'react-hot-toast'

function TabBtn({ active, onClick, children }) {
  return (
    <button onClick={onClick}
      className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors ${
        active ? 'bg-indigo-600 text-white' : 'text-gray-600 hover:bg-gray-100'
      }`}>
      {children}
    </button>
  )
}

export default function AdminPage() {
  const [tab,       setTab]       = useState('analytics')
  const [analytics, setAnalytics] = useState(null)
  const [stations,  setStations]  = useState([])
  const [users,     setUsers]     = useState([])
  const [logs,      setLogs]      = useState([])
  const [broadcast, setBroadcast] = useState({ title:'', message:'' })
  const [delayModal, setDelayModal] = useState(null)
  const [delayForm,  setDelayForm]  = useState({ delayMinutes:0, message:'' })

  useEffect(() => {
    adminApi.analytics().then(r => setAnalytics(r.data.data)).catch(() => {})
    adminApi.stations().then(r => setStations(r.data.data || [])).catch(() => {})
    adminApi.users().then(r => setUsers(r.data.data || [])).catch(() => {})
    adminApi.logs().then(r => setLogs(r.data.data || [])).catch(() => {})
  }, [])

  const setDelay = async () => {
    try {
      await adminApi.setDelay(delayModal.id, delayForm)
      toast.success('Delay set')
      setDelayModal(null)
    } catch { toast.error('Failed') }
  }

  const toggleStation = async (id) => {
    try {
      await adminApi.toggleStation(id)
      setStations(p => p.map(s => s.id === id ? { ...s, isActive: !s.isActive } : s))
      toast.success('Station updated')
    } catch { toast.error('Failed') }
  }

  const toggleUser = async (id) => {
    try {
      await adminApi.toggleUser(id)
      setUsers(p => p.map(u => u.id === id ? { ...u, isActive: !u.isActive } : u))
      toast.success('User updated')
    } catch { toast.error('Failed') }
  }

  const sendBroadcast = async (e) => {
    e.preventDefault()
    try {
      await adminApi.broadcast(broadcast)
      toast.success('Broadcast sent to all users')
      setBroadcast({ title:'', message:'' })
    } catch { toast.error('Failed') }
  }

  const hourData = analytics?.tripsByHour || []
  const routeData = (analytics?.topRoutes || []).slice(0,5).map(r => ({
    name: `${r.source?.split(' ')[0]}→${r.destination?.split(' ')[0]}`, count: Number(r.count)
  }))

  return (
    <Layout>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
          <Shield size={22} className="text-indigo-600"/> Admin Panel
        </h1>
      </div>

      {/* Tabs */}
      <div className="flex gap-2 mb-6 flex-wrap">
        {['analytics','stations','users','broadcast','logs'].map(t => (
          <TabBtn key={t} active={tab===t} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase()+t.slice(1)}
          </TabBtn>
        ))}
      </div>

      {/* Analytics Tab */}
      {tab === 'analytics' && (
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }}>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-6">
            <div className="card text-center">
              <Users size={20} className="mx-auto text-indigo-400 mb-1"/>
              <p className="text-2xl font-bold">{analytics?.totalUsers ?? '—'}</p>
              <p className="text-xs text-gray-500">Total Users</p>
            </div>
            <div className="card text-center">
              <Train size={20} className="mx-auto text-green-500 mb-1"/>
              <p className="text-2xl font-bold">{analytics?.totalTrips ?? '—'}</p>
              <p className="text-xs text-gray-500">Total Trips</p>
            </div>
            <div className="card text-center">
              <BarChart2 size={20} className="mx-auto text-blue-400 mb-1"/>
              <p className="text-2xl font-bold">{routeData.length}</p>
              <p className="text-xs text-gray-500">Tracked Routes</p>
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="card">
              <h3 className="font-semibold mb-3 text-gray-900">Trips by Hour</h3>
              <ResponsiveContainer width="100%" height={200}>
                <BarChart data={hourData}>
                  <XAxis dataKey="hour" tick={{ fontSize:10 }}/>
                  <YAxis tick={{ fontSize:10 }}/>
                  <Tooltip/>
                  <Bar dataKey="count" fill="#6366f1" radius={[3,3,0,0]}/>
                </BarChart>
              </ResponsiveContainer>
            </div>
            <div className="card">
              <h3 className="font-semibold mb-3 text-gray-900">Top Routes</h3>
              {routeData.length === 0 ? (
                <p className="text-sm text-gray-400 py-8 text-center">No trip data yet</p>
              ) : (
                <ResponsiveContainer width="100%" height={200}>
                  <BarChart data={routeData} layout="vertical">
                    <XAxis type="number" tick={{ fontSize:10 }}/>
                    <YAxis dataKey="name" type="category" tick={{ fontSize:9 }} width={80}/>
                    <Tooltip/>
                    <Bar dataKey="count" fill="#10b981" radius={[0,3,3,0]}/>
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>
        </motion.div>
      )}

      {/* Stations Tab */}
      {tab === 'stations' && (
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }}>
          <div className="card overflow-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-100 text-left text-xs text-gray-500 uppercase">
                  <th className="pb-2 font-medium">Station</th>
                  <th className="pb-2 font-medium">Line</th>
                  <th className="pb-2 font-medium">Delay</th>
                  <th className="pb-2 font-medium">Status</th>
                  <th className="pb-2 font-medium">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {stations.map(s => (
                  <tr key={s.id} className="hover:bg-gray-50">
                    <td className="py-2 font-medium text-gray-900">{s.name}</td>
                    <td className="py-2 text-gray-500">{s.line?.name}</td>
                    <td className="py-2">
                      {s.delayMinutes > 0
                        ? <span className="badge-high">{s.delayMinutes}min delay</span>
                        : <span className="text-gray-400">None</span>}
                    </td>
                    <td className="py-2">
                      <span className={s.isActive ? 'badge-low' : 'text-gray-400 text-xs'}>
                        {s.isActive ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="py-2 flex gap-2">
                      <button onClick={() => { setDelayModal(s); setDelayForm({ delayMinutes: s.delayMinutes, message: s.delayMessage || '' }) }}
                        className="text-xs text-orange-600 hover:underline">
                        Set delay
                      </button>
                      <button onClick={() => toggleStation(s.id)}
                        className="text-xs text-blue-600 hover:underline">
                        {s.isActive ? 'Disable' : 'Enable'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Delay Modal */}
          {delayModal && (
            <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50 p-4">
              <div className="bg-white rounded-2xl p-6 w-full max-w-sm shadow-xl">
                <h3 className="font-semibold mb-4">Set Delay — {delayModal.name}</h3>
                <div className="space-y-3">
                  <div>
                    <label className="block text-xs text-gray-500 mb-1">Delay (minutes)</label>
                    <input className="input" type="number" min="0"
                      value={delayForm.delayMinutes}
                      onChange={e => setDelayForm(p => ({...p, delayMinutes: parseInt(e.target.value)}))}/>
                  </div>
                  <div>
                    <label className="block text-xs text-gray-500 mb-1">Message</label>
                    <input className="input" type="text" placeholder="Reason for delay..."
                      value={delayForm.message}
                      onChange={e => setDelayForm(p => ({...p, message: e.target.value}))}/>
                  </div>
                  <div className="flex gap-2 pt-1">
                    <button onClick={setDelay} className="btn-primary flex-1">Apply</button>
                    <button onClick={() => setDelayModal(null)} className="btn-secondary flex-1">Cancel</button>
                  </div>
                </div>
              </div>
            </div>
          )}
        </motion.div>
      )}

      {/* Users Tab */}
      {tab === 'users' && (
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }}>
          <div className="card overflow-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-100 text-left text-xs text-gray-500 uppercase">
                  <th className="pb-2 font-medium">Name</th>
                  <th className="pb-2 font-medium">Email</th>
                  <th className="pb-2 font-medium">Role</th>
                  <th className="pb-2 font-medium">Status</th>
                  <th className="pb-2 font-medium">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {users.map(u => (
                  <tr key={u.id} className="hover:bg-gray-50">
                    <td className="py-2 font-medium">{u.name}</td>
                    <td className="py-2 text-gray-500">{u.email}</td>
                    <td className="py-2">
                      <span className={u.role === 'ADMIN' ? 'badge-high' : 'badge-low'}>{u.role}</span>
                    </td>
                    <td className="py-2">
                      <span className={u.isActive ? 'badge-low' : 'text-gray-400 text-xs'}>
                        {u.isActive ? 'Active' : 'Banned'}
                      </span>
                    </td>
                    <td className="py-2">
                      {u.role !== 'ADMIN' && (
                        <button onClick={() => toggleUser(u.id)}
                          className={`text-xs hover:underline ${u.isActive ? 'text-red-500' : 'text-green-600'}`}>
                          {u.isActive ? 'Ban' : 'Unban'}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </motion.div>
      )}

      {/* Broadcast Tab */}
      {tab === 'broadcast' && (
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }} className="max-w-md">
          <div className="card">
            <h3 className="font-semibold mb-4 flex items-center gap-2">
              <Bell size={16} className="text-indigo-500"/> Send Broadcast Notification
            </h3>
            <form onSubmit={sendBroadcast} className="space-y-3">
              <div>
                <label className="block text-xs text-gray-500 mb-1">Title</label>
                <input className="input" placeholder="e.g. Service disruption on Red Line"
                  value={broadcast.title}
                  onChange={e => setBroadcast(p => ({...p, title: e.target.value}))} required/>
              </div>
              <div>
                <label className="block text-xs text-gray-500 mb-1">Message</label>
                <textarea className="input resize-none" rows={3}
                  placeholder="Detailed message for all users..."
                  value={broadcast.message}
                  onChange={e => setBroadcast(p => ({...p, message: e.target.value}))} required/>
              </div>
              <button type="submit" className="btn-primary w-full">Send to all users</button>
            </form>
          </div>
        </motion.div>
      )}

      {/* Logs Tab */}
      {tab === 'logs' && (
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }}>
          <div className="card overflow-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-100 text-left text-xs text-gray-500 uppercase">
                  <th className="pb-2 font-medium">Action</th>
                  <th className="pb-2 font-medium">Entity</th>
                  <th className="pb-2 font-medium">Details</th>
                  <th className="pb-2 font-medium">Time</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {logs.map(log => (
                  <tr key={log.id} className="hover:bg-gray-50">
                    <td className="py-2 font-medium text-gray-900">{log.action}</td>
                    <td className="py-2 text-gray-500">{log.targetEntity} #{log.targetId}</td>
                    <td className="py-2 text-gray-400 text-xs">{log.details}</td>
                    <td className="py-2 text-gray-400 text-xs">
                      {new Date(log.performedAt).toLocaleString('en-IN', { dateStyle:'short', timeStyle:'short' })}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {logs.length === 0 && <p className="text-center text-gray-400 py-8 text-sm">No logs yet</p>}
          </div>
        </motion.div>
      )}
    </Layout>
  )
}
