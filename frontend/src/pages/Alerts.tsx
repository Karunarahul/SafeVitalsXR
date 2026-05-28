import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';
import { AlertTriangle, Clock, ShieldAlert } from 'lucide-react';
import { motion } from 'framer-motion';

const alerts = [
  { id: 1, type: 'critical', title: 'Tachycardia Detected', time: '10:42 AM', value: '142 BPM', desc: 'Heart rate exceeded threshold for > 2 mins.' },
  { id: 2, type: 'warning', title: 'Mild Hypoxia', time: '09:15 AM', value: '92% SpO2', desc: 'Oxygen saturation dropped below 95%.' },
  { id: 3, type: 'info', title: 'Sensor Disconnect', time: '08:00 AM', value: 'Motion', desc: 'Left arm IMU connection unstable.' },
];

const Alerts: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="p-6 h-full flex flex-col gap-6 overflow-y-auto">
        <header className="flex justify-between items-end">
          <div>
            <h1 className="text-3xl font-bold text-danger neon-danger tracking-widest uppercase">Emergency Alerts</h1>
            <p className="text-danger/70 tracking-wider text-sm mt-1">System Anomalies & Critical Events</p>
          </div>
          <div className="flex gap-4">
             <button className="px-4 py-2 rounded-lg bg-danger/20 border border-danger/50 text-white font-bold tracking-widest uppercase text-sm hover:bg-danger/40 transition-colors">
               Acknowledge All
             </button>
          </div>
        </header>

        <div className="flex-1 space-y-4">
          {alerts.map((alert, index) => (
            <motion.div 
              key={alert.id}
              initial={{ opacity: 0, x: -50 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ delay: index * 0.1 }}
              className={`p-6 rounded-xl border flex items-start gap-6 backdrop-blur-md ${
                alert.type === 'critical' ? 'bg-danger/10 border-danger/50 shadow-[0_0_20px_rgba(255,42,42,0.2)]' :
                alert.type === 'warning' ? 'bg-warning/10 border-warning/50' : 'bg-white/5 border-white/20'
              }`}
            >
              <div className={`p-3 rounded-full ${
                alert.type === 'critical' ? 'bg-danger/20 text-danger' :
                alert.type === 'warning' ? 'bg-warning/20 text-warning' : 'bg-white/10 text-gray-300'
              }`}>
                {alert.type === 'critical' ? <ShieldAlert size={32} /> : <AlertTriangle size={32} />}
              </div>
              
              <div className="flex-1">
                <div className="flex justify-between items-start mb-2">
                  <h2 className={`text-xl font-bold uppercase tracking-widest ${
                    alert.type === 'critical' ? 'text-danger' :
                    alert.type === 'warning' ? 'text-warning' : 'text-white'
                  }`}>{alert.title}</h2>
                  <div className="flex items-center gap-2 text-gray-400 text-sm">
                    <Clock size={14} /> {alert.time}
                  </div>
                </div>
                <p className="text-gray-300 mb-2">{alert.desc}</p>
                <div className="inline-block bg-black/50 px-3 py-1 rounded border border-white/10 font-mono text-sm">
                  Recorded Value: <span className="text-white font-bold">{alert.value}</span>
                </div>
              </div>

              {alert.type === 'critical' && (
                <div className="flex flex-col gap-2">
                  <button className="px-4 py-2 bg-danger text-white font-bold rounded hover:bg-danger/80 transition uppercase tracking-widest text-xs">Deploy Team</button>
                  <button className="px-4 py-2 bg-transparent border border-danger text-danger font-bold rounded hover:bg-danger/20 transition uppercase tracking-widest text-xs">Dismiss</button>
                </div>
              )}
            </motion.div>
          ))}
        </div>
      </div>
    </DashboardLayout>
  );
};

export default Alerts;