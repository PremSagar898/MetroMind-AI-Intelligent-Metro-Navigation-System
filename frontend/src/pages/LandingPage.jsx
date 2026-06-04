import { Link } from 'react-router-dom'
import { motion } from 'framer-motion'
import { Train, Zap, MapPin, BarChart2, Shield, Clock } from 'lucide-react'

const features = [
  { icon: Zap,      title: 'AI-Powered Routes',     desc: 'Dijkstra + ML congestion weighting gives you the smartest path, not just the shortest.' },
  { icon: BarChart2,title: 'Live Predictions',       desc: 'Random Forest model predicts congestion and delay probability in real time.' },
  { icon: MapPin,   title: 'Hyderabad Metro',        desc: 'Full HMRL network: Red, Blue, and Green lines with interchange detection.' },
  { icon: Clock,    title: 'Travel History',         desc: 'Every trip saved. See your patterns, favorite routes, and total journeys.' },
  { icon: Shield,   title: 'Secure & Fast',          desc: 'JWT authentication, BCrypt passwords, role-based access control.' },
  { icon: Train,    title: 'Admin Control',          desc: 'Station delay alerts, fare updates, broadcast notifications in one panel.' }
]

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-white">
      {/* Header */}
      <nav className="border-b border-gray-100 px-6 h-16 flex items-center justify-between max-w-7xl mx-auto">
        <div className="flex items-center gap-2 font-bold text-indigo-600 text-lg">
          <Train size={22}/> MetroMind AI
        </div>
        <div className="flex gap-3">
          <Link to="/login"    className="btn-secondary text-sm">Login</Link>
          <Link to="/register" className="btn-primary  text-sm">Get Started</Link>
        </div>
      </nav>

      {/* Hero */}
      <section className="max-w-7xl mx-auto px-6 pt-20 pb-16 text-center">
        <motion.div initial={{ opacity:0, y:20 }} animate={{ opacity:1, y:0 }} transition={{ duration:0.5 }}>
          <span className="inline-flex items-center gap-1.5 bg-indigo-50 text-indigo-600 text-xs font-medium px-3 py-1 rounded-full mb-6">
            <Zap size={12}/> Powered by Machine Learning
          </span>
          <h1 className="text-5xl font-bold text-gray-900 leading-tight mb-4">
            Navigate Hyderabad Metro<br/>
            <span className="text-indigo-600">Like Never Before</span>
          </h1>
          <p className="text-lg text-gray-500 max-w-xl mx-auto mb-8">
            AI-powered route optimization with real-time congestion prediction. 
            Your smartest metro companion.
          </p>
          <div className="flex gap-3 justify-center">
            <Link to="/register" className="btn-primary px-6 py-3 text-base">Find My Route</Link>
            <Link to="/routes"   className="btn-secondary px-6 py-3 text-base">Try without account</Link>
          </div>
        </motion.div>

        {/* Stats */}
        <motion.div initial={{ opacity:0 }} animate={{ opacity:1 }} transition={{ delay:0.3 }}
          className="mt-16 grid grid-cols-3 gap-8 max-w-lg mx-auto">
          {[['62+','Stations'],['3','Metro Lines'],['87%','ML Accuracy']].map(([v,l]) => (
            <div key={l} className="text-center">
              <div className="text-3xl font-bold text-indigo-600">{v}</div>
              <div className="text-sm text-gray-500 mt-1">{l}</div>
            </div>
          ))}
        </motion.div>
      </section>

      {/* Features */}
      <section className="bg-gray-50 py-16">
        <div className="max-w-7xl mx-auto px-6">
          <h2 className="text-2xl font-bold text-center text-gray-900 mb-10">Everything you need</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {features.map(({ icon: Icon, title, desc }, i) => (
              <motion.div key={title} initial={{ opacity:0, y:20 }} animate={{ opacity:1, y:0 }}
                transition={{ delay: i * 0.1 }}
                className="card hover:shadow-md transition-shadow">
                <div className="w-10 h-10 bg-indigo-50 rounded-xl flex items-center justify-center mb-3">
                  <Icon size={20} className="text-indigo-600"/>
                </div>
                <h3 className="font-semibold text-gray-900 mb-1">{title}</h3>
                <p className="text-sm text-gray-500 leading-relaxed">{desc}</p>
              </motion.div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-16 text-center">
        <h2 className="text-2xl font-bold text-gray-900 mb-4">Ready to travel smarter?</h2>
        <Link to="/register" className="btn-primary px-8 py-3 text-base">Create free account</Link>
      </section>

      <footer className="border-t border-gray-100 py-6 text-center text-sm text-gray-400">
        MetroMind AI — Built with Java Spring Boot · React · Python ML
      </footer>
    </div>
  )
}
