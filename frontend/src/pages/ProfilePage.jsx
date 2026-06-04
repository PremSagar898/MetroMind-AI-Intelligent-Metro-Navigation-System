import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { Layout } from '../components/layout/Layout'
import { motion } from 'framer-motion'
import { User, Mail, Phone, Shield, Calendar, Edit2, Check, X } from 'lucide-react'
import toast from 'react-hot-toast'
import api from '../api/client'

export default function ProfilePage() {
  const { user, logout } = useAuth()
  const [editing, setEditing] = useState(false)
  const [form, setForm]       = useState({ name: user?.name || '', phone: user?.phone || '' })
  const [saving, setSaving]   = useState(false)

  const save = async () => {
    setSaving(true)
    try {
      await api.patch('/user/profile', form)
      toast.success('Profile updated')
      setEditing(false)
    } catch {
      toast.error('Update failed')
    } finally { setSaving(false) }
  }

  const fields = [
    { icon: User,     label: 'Name',       value: user?.name,  key: 'name'  },
    { icon: Mail,     label: 'Email',      value: user?.email, key: 'email', readonly: true },
    { icon: Phone,    label: 'Phone',      value: user?.phone || '—', key: 'phone' },
    { icon: Shield,   label: 'Role',       value: user?.role,  key: 'role',  readonly: true },
  ]

  return (
    <Layout>
      <div className="max-w-lg mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
          <User size={22} className="text-indigo-600" /> My Profile
        </h1>

        <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }}>
          {/* Avatar */}
          <div className="card mb-4 flex items-center gap-4">
            <div className="w-16 h-16 rounded-full bg-indigo-100 flex items-center justify-center text-2xl font-bold text-indigo-600 flex-shrink-0">
              {user?.name?.[0]?.toUpperCase()}
            </div>
            <div>
              <p className="font-semibold text-gray-900 text-lg">{user?.name}</p>
              <p className="text-sm text-gray-500">{user?.email}</p>
              <span className={`text-xs font-medium px-2 py-0.5 rounded-full mt-1 inline-block ${
                user?.role === 'ADMIN'
                  ? 'bg-red-100 text-red-700'
                  : 'bg-green-100 text-green-700'
              }`}>
                {user?.role}
              </span>
            </div>
          </div>

          {/* Fields */}
          <div className="card mb-4">
            <div className="flex items-center justify-between mb-4">
              <h2 className="font-semibold text-gray-900">Account Details</h2>
              {!editing ? (
                <button onClick={() => setEditing(true)}
                  className="flex items-center gap-1 text-sm text-indigo-600 hover:underline">
                  <Edit2 size={14} /> Edit
                </button>
              ) : (
                <div className="flex gap-2">
                  <button onClick={save} disabled={saving}
                    className="flex items-center gap-1 text-sm text-green-600 hover:underline">
                    <Check size={14} /> {saving ? 'Saving...' : 'Save'}
                  </button>
                  <button onClick={() => setEditing(false)}
                    className="flex items-center gap-1 text-sm text-gray-400 hover:underline">
                    <X size={14} /> Cancel
                  </button>
                </div>
              )}
            </div>

            <div className="space-y-4">
              {fields.map(({ icon: Icon, label, value, key, readonly }) => (
                <div key={key} className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-gray-50 flex items-center justify-center flex-shrink-0">
                    <Icon size={15} className="text-gray-400" />
                  </div>
                  <div className="flex-1">
                    <p className="text-xs text-gray-400">{label}</p>
                    {editing && !readonly ? (
                      <input
                        className="input mt-0.5 py-1 text-sm"
                        value={form[key] || ''}
                        onChange={e => setForm(p => ({ ...p, [key]: e.target.value }))}
                      />
                    ) : (
                      <p className="text-sm font-medium text-gray-900">{value}</p>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Danger zone */}
          <div className="card border border-red-100">
            <h2 className="font-semibold text-gray-900 mb-3">Account Actions</h2>
            <button
              onClick={logout}
              className="w-full py-2 rounded-lg border border-red-200 text-red-600 text-sm font-medium hover:bg-red-50 transition-colors"
            >
              Sign out of all devices
            </button>
          </div>
        </motion.div>
      </div>
    </Layout>
  )
}
