import { useState, useEffect } from 'react'
import { userApi } from '../api/services'
import { Layout } from '../components/layout/Layout'
import { Bell, CheckCheck } from 'lucide-react'
import toast from 'react-hot-toast'

const TYPE_COLORS = {
  DELAY:       'bg-red-50    border-red-200    text-red-700',
  FARE_UPDATE: 'bg-blue-50   border-blue-200   text-blue-700',
  ALERT:       'bg-amber-50  border-amber-200  text-amber-700',
  SYSTEM:      'bg-gray-50   border-gray-200   text-gray-700'
}

export default function NotificationsPage() {
  const [notifs,  setNotifs]  = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    userApi.notifications()
      .then(r => setNotifs(r.data.data || []))
      .catch(() => toast.error('Failed to load'))
      .finally(() => setLoading(false))
  }, [])

  const markRead = async (id) => {
    await userApi.markRead(id)
    setNotifs(p => p.map(n => n.id === id ? { ...n, isRead: true } : n))
  }

  const unread = notifs.filter(n => !n.isRead).length

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
            <Bell size={22} className="text-indigo-600"/> Notifications
          </h1>
          {unread > 0 && (
            <span className="text-xs bg-red-100 text-red-600 px-2 py-0.5 rounded-full font-medium">
              {unread} unread
            </span>
          )}
        </div>

        {loading ? (
          <div className="text-center py-12 text-gray-400">Loading...</div>
        ) : notifs.length === 0 ? (
          <div className="card text-center py-12 text-gray-400">
            <Bell size={40} className="mx-auto mb-3 opacity-30"/>
            <p>No notifications yet</p>
          </div>
        ) : (
          <div className="space-y-3">
            {notifs.map(n => (
              <div key={n.id}
                className={`border rounded-xl p-4 transition-opacity ${TYPE_COLORS[n.type]} ${n.isRead ? 'opacity-60' : ''}`}>
                <div className="flex items-start justify-between gap-3">
                  <div className="flex-1">
                    <p className="font-medium text-sm">{n.title}</p>
                    <p className="text-sm mt-0.5 opacity-80">{n.message}</p>
                    <p className="text-xs mt-1 opacity-60">
                      {new Date(n.createdAt).toLocaleString('en-IN', { dateStyle:'short', timeStyle:'short' })}
                    </p>
                  </div>
                  {!n.isRead && (
                    <button onClick={() => markRead(n.id)}
                      className="flex-shrink-0 p-1 hover:opacity-70 mt-0.5" title="Mark as read">
                      <CheckCheck size={16}/>
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </Layout>
  )
}
