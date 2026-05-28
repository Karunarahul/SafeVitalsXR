import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';
import { motion } from 'framer-motion';
import { XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, AreaChart, Area } from 'recharts';
import { Heart, Activity, Droplet } from 'lucide-react';

const heartRateData = Array.from({ length: 20 }, (_, i) => ({ time: i, value: 70 + Math.random() * 10 }));
const spo2Data = Array.from({ length: 20 }, (_, i) => ({ time: i, value: 96 + Math.random() * 4 }));

const LiveVitals: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="p-6 h-full flex flex-col gap-6 overflow-y-auto">
        <header className="flex justify-between items-end">
          <div>
            <h1 className="text-3xl font-bold neon-text tracking-widest uppercase">Live Vitals Monitoring</h1>
            <p className="text-primary/70 tracking-wider text-sm mt-1">Real-time Telemetry & Diagnostics</p>
          </div>
          <div className="flex gap-4">
            <span className="px-4 py-1 rounded-full bg-success/20 text-success border border-success/50 text-xs font-bold tracking-widest flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-success animate-pulse" /> RECORDING
            </span>
          </div>
        </header>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 flex-1">
          {/* Heart Rate Chart */}
          <motion.div 
            className="glass-panel p-6 flex flex-col"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <div className="flex justify-between items-center mb-4">
              <div className="flex items-center gap-2 text-danger">
                <Heart size={24} />
                <h2 className="text-lg font-bold tracking-widest uppercase">Heart Rate</h2>
              </div>
              <span className="text-3xl font-mono font-bold text-white">72 <span className="text-sm text-gray-500">BPM</span></span>
            </div>
            <div className="flex-1 min-h-[200px]">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={heartRateData}>
                  <defs>
                    <linearGradient id="colorHeart" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#FF2A2A" stopOpacity={0.3}/>
                      <stop offset="95%" stopColor="#FF2A2A" stopOpacity={0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.1)" />
                  <XAxis dataKey="time" hide />
                  <YAxis domain={['dataMin - 10', 'dataMax + 10']} stroke="rgba(255,255,255,0.3)" />
                  <Tooltip 
                    contentStyle={{ backgroundColor: 'rgba(10,25,47,0.9)', borderColor: 'rgba(255,42,42,0.5)' }}
                    itemStyle={{ color: '#FF2A2A' }}
                  />
                  <Area type="monotone" dataKey="value" stroke="#FF2A2A" fillOpacity={1} fill="url(#colorHeart)" strokeWidth={3} />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </motion.div>

          {/* SpO2 Chart */}
          <motion.div 
            className="glass-panel p-6 flex flex-col"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <div className="flex justify-between items-center mb-4">
              <div className="flex items-center gap-2 text-primary">
                <Droplet size={24} />
                <h2 className="text-lg font-bold tracking-widest uppercase">Blood Oxygen</h2>
              </div>
              <span className="text-3xl font-mono font-bold text-white">98 <span className="text-sm text-gray-500">%</span></span>
            </div>
            <div className="flex-1 min-h-[200px]">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={spo2Data}>
                  <defs>
                    <linearGradient id="colorSpO2" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#00F0FF" stopOpacity={0.3}/>
                      <stop offset="95%" stopColor="#00F0FF" stopOpacity={0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.1)" />
                  <XAxis dataKey="time" hide />
                  <YAxis domain={['dataMin - 2', 'dataMax + 2']} stroke="rgba(255,255,255,0.3)" />
                  <Tooltip 
                    contentStyle={{ backgroundColor: 'rgba(10,25,47,0.9)', borderColor: 'rgba(0,240,255,0.5)' }}
                    itemStyle={{ color: '#00F0FF' }}
                  />
                  <Area type="monotone" dataKey="value" stroke="#00F0FF" fillOpacity={1} fill="url(#colorSpO2)" strokeWidth={3} />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </motion.div>

          {/* ECG Full Waveform */}
          <motion.div 
            className="glass-panel p-6 col-span-1 lg:col-span-2 flex flex-col"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.3 }}
          >
            <div className="flex justify-between items-center mb-4">
              <div className="flex items-center gap-2 text-secondary">
                <Activity size={24} />
                <h2 className="text-lg font-bold tracking-widest uppercase">Electrocardiogram (ECG)</h2>
              </div>
              <span className="text-sm font-mono text-gray-400 bg-black/50 px-3 py-1 rounded-md border border-white/10">SWEEP SPEED: 25 mm/s</span>
            </div>
            <div className="flex-1 min-h-[200px] relative bg-[url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMCIgaGVpZ2h0PSIzMCI+PGRlZnM+PHBhdHRlcm4gaWQ9ImdyaWQiIHdpZHRoPSIzMCIgaGVpZ2h0PSIzMCIgcGF0dGVyblVuaXRzPSJ1c2VyU3BhY2VPblVzZSI+PHBhdGggZD0iTSAzMCAwIEwgMCAwIDAgMzAiIGZpbGw9Im5vbmUiIHN0cm9rZT0icmdiYSgyNTUsMjU1LDI1NSwwLjA1KSIgc3Ryb2tlLXdpZHRoPSIxIi8+PC9wYXR0ZXJuPjwvZGVmcz48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSJ1cmwoI2dyaWQpIi8+PC9zdmc+')] rounded-xl border border-white/5 flex items-center overflow-hidden">
               {/* Animated ECG SVG */}
               <svg viewBox="0 0 1000 100" className="w-full h-full stroke-secondary fill-none drop-shadow-[0_0_8px_rgba(138,43,226,0.8)]" strokeWidth="2" strokeLinejoin="round" strokeLinecap="round" preserveAspectRatio="none">
                  <polyline points="-100,50 0,50 20,50 30,40 40,60 50,50 70,50 80,30 90,90 100,10 110,60 120,50 150,50 160,40 170,50 300,50 320,50 330,40 340,60 350,50 370,50 380,30 390,90 400,10 410,60 420,50 450,50 460,40 470,50 600,50 620,50 630,40 640,60 650,50 670,50 680,30 690,90 700,10 710,60 720,50 750,50 760,40 770,50 900,50 920,50 930,40 940,60 950,50 970,50 980,30 990,90 1000,10 1010,60 1020,50 1050,50 1060,40 1070,50 1200,50" 
                            className="animate-[ecg-slide_3s_linear_infinite]" />
               </svg>
               <style>{`@keyframes ecg-slide { from { transform: translateX(0); } to { transform: translateX(-30%); } }`}</style>
               {/* Fading gradient at the end to simulate drawing */}
               <div className="absolute right-0 top-0 w-32 h-full bg-gradient-to-l from-background to-transparent" />
               <div className="absolute right-0 top-0 w-1 h-full bg-secondary shadow-[0_0_15px_rgba(138,43,226,1)]" />
            </div>
          </motion.div>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default LiveVitals;