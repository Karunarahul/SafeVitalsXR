import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';
import { Heart, Droplet, Thermometer, Activity, User, Phone, Zap } from 'lucide-react';
import { motion } from 'framer-motion';

const Dashboard: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="flex h-full w-full gap-4">
        {/* Left Panel: Patient Profile */}
        <div className="w-1/4 h-full flex flex-col gap-4">
          <motion.div 
            className="glass-panel p-6 flex-1 flex flex-col"
            initial={{ opacity: 0, x: -50 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 0.5 }}
          >
            <div className="flex items-center gap-4 mb-6">
              <div className="w-16 h-16 rounded-full bg-primary/20 flex items-center justify-center border border-primary/50">
                <User size={32} className="text-primary" />
              </div>
              <div>
                <h2 className="text-xl font-bold text-white tracking-wider">JOHN DOE</h2>
                <p className="text-sm text-gray-400">ID: PT-8472-X</p>
              </div>
            </div>

            <div className="space-y-4 mb-6">
              <div className="flex justify-between border-b border-white/10 pb-2">
                <span className="text-gray-400">Age</span>
                <span className="text-white font-mono">42</span>
              </div>
              <div className="flex justify-between border-b border-white/10 pb-2">
                <span className="text-gray-400">Blood Group</span>
                <span className="text-primary font-bold">O+</span>
              </div>
              <div className="flex justify-between border-b border-white/10 pb-2">
                <span className="text-gray-400">Height / Weight</span>
                <span className="text-white font-mono">182cm / 78kg</span>
              </div>
            </div>

            <div className="mt-auto">
              <h3 className="text-sm text-primary uppercase tracking-widest mb-3">Emergency Contact</h3>
              <div className="bg-black/30 p-3 rounded-lg flex items-center gap-3 border border-white/10">
                <Phone size={18} className="text-gray-400" />
                <div>
                  <p className="text-white text-sm">Jane Doe</p>
                  <p className="text-gray-400 text-xs">+1 (555) 019-2834</p>
                </div>
              </div>
            </div>
            
            <div className="mt-6 p-4 rounded-xl bg-gradient-to-br from-primary/20 to-secondary/20 border border-primary/30 text-center relative overflow-hidden">
               <div className="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-transparent via-primary to-transparent" />
               <h3 className="text-xs uppercase text-gray-300 tracking-widest mb-1">AI Health Score</h3>
               <div className="text-4xl font-bold neon-text">94<span className="text-lg text-primary">/100</span></div>
               <p className="text-xs text-success mt-2 flex items-center justify-center gap-1">
                 <Zap size={12} />
                 OPTIMAL STATE
               </p>
            </div>
          </motion.div>
        </div>

        {/* Center Panel: Digital Twin (Placeholder for Three.js) */}
        <div className="w-2/4 h-full relative glass-panel flex flex-col items-center justify-center overflow-hidden border border-primary/20 shadow-[0_0_30px_rgba(0,240,255,0.1)]">
           <div className="absolute inset-0 bg-[radial-gradient(circle_at_center,rgba(0,240,255,0.1)_0%,transparent_70%)]" />
           <motion.div
             initial={{ scale: 0.9, opacity: 0 }}
             animate={{ scale: 1, opacity: 1 }}
             transition={{ duration: 1 }}
             className="z-10 text-center"
           >
              {/* We will embed the 3D model here */}
              <div className="w-64 h-[500px] border border-dashed border-primary/50 rounded-full flex flex-col items-center justify-center text-primary/50 relative">
                 <User size={100} className="mb-4 opacity-50" />
                 <p className="tracking-widest text-sm uppercase">Loading Digital Twin...</p>
                 {/* Scanning line animation */}
                 <motion.div 
                   className="absolute top-0 left-0 w-full h-2 bg-primary/80 blur-sm shadow-[0_0_15px_rgba(0,240,255,1)] rounded-full"
                   animate={{ top: ['0%', '100%', '0%'] }}
                   transition={{ duration: 4, repeat: Infinity, ease: "linear" }}
                 />
              </div>
           </motion.div>
           
           <div className="absolute bottom-6 left-0 right-0 flex justify-center gap-4 z-10">
              <div className="bg-black/50 backdrop-blur px-6 py-2 rounded-full border border-white/10 flex gap-6">
                 <div className="flex items-center gap-2"><span className="w-2 h-2 rounded-full bg-success animate-pulse" /> <span className="text-xs text-gray-300 uppercase tracking-wider">Sensors Active</span></div>
                 <div className="flex items-center gap-2"><span className="w-2 h-2 rounded-full bg-primary" /> <span className="text-xs text-gray-300 uppercase tracking-wider">Neural Sync: 99%</span></div>
              </div>
           </div>
        </div>

        {/* Right Panel: Live Vitals */}
        <div className="w-1/4 h-full flex flex-col gap-4">
          <motion.div 
            className="glass-panel p-4 flex-1 flex flex-col gap-3"
            initial={{ opacity: 0, x: 50 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 0.5 }}
          >
            <h3 className="text-sm text-primary uppercase tracking-widest pl-2 border-l-2 border-primary mb-2">Live Telemetry</h3>
            
            {/* Heart Rate */}
            <div className="bg-black/40 border border-white/10 p-4 rounded-xl relative overflow-hidden group hover:border-danger/50 transition-colors">
              <div className="flex justify-between items-start mb-2">
                <div className="flex items-center gap-2 text-danger">
                  <Heart size={18} className="animate-pulse" />
                  <span className="text-xs uppercase tracking-wider">Heart Rate</span>
                </div>
                <span className="text-xs text-gray-500">BPM</span>
              </div>
              <div className="text-3xl font-mono font-bold text-white">72 <span className="text-sm text-success">↑</span></div>
              {/* Mini sparkline placeholder */}
              <div className="absolute bottom-0 left-0 w-full h-8 opacity-30 bg-gradient-to-t from-danger to-transparent blur-[10px]" />
            </div>

            {/* SpO2 */}
            <div className="bg-black/40 border border-white/10 p-4 rounded-xl relative overflow-hidden group hover:border-primary/50 transition-colors">
              <div className="flex justify-between items-start mb-2">
                <div className="flex items-center gap-2 text-primary">
                  <Droplet size={18} />
                  <span className="text-xs uppercase tracking-wider">Blood Oxygen</span>
                </div>
                <span className="text-xs text-gray-500">%</span>
              </div>
              <div className="text-3xl font-mono font-bold text-white">98 <span className="text-sm text-gray-400">~</span></div>
              <div className="absolute bottom-0 left-0 w-full h-8 opacity-30 bg-gradient-to-t from-primary to-transparent blur-[10px]" />
            </div>

            {/* Temperature */}
            <div className="bg-black/40 border border-white/10 p-4 rounded-xl relative overflow-hidden group hover:border-warning/50 transition-colors">
              <div className="flex justify-between items-start mb-2">
                <div className="flex items-center gap-2 text-warning">
                  <Thermometer size={18} />
                  <span className="text-xs uppercase tracking-wider">Temperature</span>
                </div>
                <span className="text-xs text-gray-500">°C</span>
              </div>
              <div className="text-3xl font-mono font-bold text-white">36.7 <span className="text-sm text-gray-400">~</span></div>
              <div className="absolute bottom-0 left-0 w-full h-8 opacity-30 bg-gradient-to-t from-warning to-transparent blur-[10px]" />
            </div>

            {/* ECG/Motion */}
            <div className="bg-black/40 border border-white/10 p-4 rounded-xl relative overflow-hidden group hover:border-secondary/50 transition-colors flex-1 flex flex-col">
              <div className="flex justify-between items-start mb-2">
                <div className="flex items-center gap-2 text-secondary">
                  <Activity size={18} />
                  <span className="text-xs uppercase tracking-wider">ECG Rhythm</span>
                </div>
                <span className="text-xs text-gray-500">Normal</span>
              </div>
              <div className="flex-1 flex items-center justify-center opacity-70">
                 {/* ECG Wave placeholder */}
                 <svg viewBox="0 0 200 50" className="w-full h-full stroke-secondary fill-none" strokeWidth="2" strokeLinejoin="round">
                    <polyline points="0,25 20,25 30,15 40,40 50,5 60,35 70,25 200,25" className="animate-[dash_2s_linear_infinite] [stroke-dasharray:200] [stroke-dashoffset:200]" />
                 </svg>
              </div>
              <style>{`@keyframes dash { to { stroke-dashoffset: 0; } }`}</style>
            </div>
          </motion.div>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default Dashboard;