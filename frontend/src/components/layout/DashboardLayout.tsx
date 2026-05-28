import React, { useState, useEffect } from 'react';
import TopBar from './TopBar';
import Sidebar from './Sidebar';
import { Headset, X, Wifi } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

interface DashboardLayoutProps {
  children: React.ReactNode;
}

const DashboardLayout: React.FC<DashboardLayoutProps> = ({ children }) => {
  const [showVRModal, setShowVRModal] = useState(false);
  const [localIp, setLocalIp] = useState<string>('');

  useEffect(() => {
    // A simple hack to get the network IP if window is available
    if (typeof window !== 'undefined') {
      const hostname = window.location.hostname;
      // If we're on localhost, give a generic 192.168.x.x hint, otherwise use the actual hostname
      setLocalIp(hostname === 'localhost' ? '192.168.x.x' : hostname);
    }
  }, []);

  return (
    <div className="flex flex-col h-screen w-screen bg-background relative overflow-hidden">
      {/* Background Ambience */}
      <div className="absolute inset-0 z-0 opacity-30 pointer-events-none">
         <div className="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] bg-primary rounded-full blur-[150px] mix-blend-screen" />
         <div className="absolute bottom-[-10%] right-[-10%] w-[30%] h-[30%] bg-secondary rounded-full blur-[120px] mix-blend-screen" />
      </div>

      <div className="z-10 w-full p-4 pb-0">
        <TopBar />
      </div>

      <div className="flex flex-1 overflow-hidden z-10 p-4 gap-4">
        <Sidebar />
        <main className="flex-1 h-full rounded-2xl overflow-hidden relative">
          {children}
        </main>
      </div>

      {/* Floating VR Button */}
      <button
        onClick={() => setShowVRModal(true)}
        className="absolute bottom-6 right-6 z-50 bg-secondary/20 hover:bg-secondary/40 border border-secondary/50 text-white p-4 rounded-full shadow-[0_0_20px_rgba(138,43,226,0.4)] transition-all hover:scale-105 flex items-center gap-2 group"
      >
        <Headset size={24} className="text-secondary group-hover:animate-pulse" />
        <span className="hidden group-hover:inline-block font-bold tracking-widest text-sm uppercase px-2">Deploy VR</span>
      </button>

      {/* VR Deployment Modal */}
      <AnimatePresence>
        {showVRModal && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="absolute inset-0 z-[100] bg-black/80 backdrop-blur-xl flex items-center justify-center p-4"
          >
            <motion.div
              initial={{ scale: 0.9, y: 20 }}
              animate={{ scale: 1, y: 0 }}
              exit={{ scale: 0.9, y: 20 }}
              className="glass-panel p-8 max-w-lg w-full relative border-secondary/50 shadow-[0_0_50px_rgba(138,43,226,0.2)]"
            >
              <button 
                onClick={() => setShowVRModal(false)}
                className="absolute top-4 right-4 text-gray-400 hover:text-white"
              >
                <X size={24} />
              </button>

              <div className="flex flex-col items-center text-center">
                <div className="w-20 h-20 rounded-full bg-secondary/20 flex items-center justify-center border border-secondary/50 mb-6 relative">
                  <Headset size={40} className="text-secondary" />
                  <span className="absolute top-0 right-0 w-4 h-4 bg-success rounded-full border-2 border-background animate-pulse" />
                </div>

                <h2 className="text-2xl font-bold text-white uppercase tracking-widest mb-2">Meta Quest Deployment</h2>
                <p className="text-gray-400 mb-8 text-sm max-w-sm">
                  To view this immersive dashboard in your VR headset, ensure the headset is on the same Wi-Fi network as this PC.
                </p>

                <div className="w-full bg-black/50 border border-white/10 rounded-xl p-6 mb-6">
                  <div className="flex items-center justify-center gap-3 mb-4 text-primary">
                    <Wifi size={20} />
                    <span className="text-sm font-bold tracking-widest uppercase">Local Network URL</span>
                  </div>
                  <div className="text-2xl font-mono text-white bg-black/50 py-3 px-4 rounded-lg border border-primary/30 break-all select-all">
                    https://{localIp}:5173
                  </div>
                </div>

                <ul className="text-left text-sm text-gray-400 space-y-3 w-full bg-white/5 p-4 rounded-lg">
                  <li className="flex gap-2">
                    <span className="text-secondary font-bold">1.</span> 
                    Open the <strong className="text-white">Meta Quest Browser</strong> in your headset.
                  </li>
                  <li className="flex gap-2">
                    <span className="text-secondary font-bold">2.</span> 
                    Type the URL exactly as shown above.
                  </li>
                  <li className="flex gap-2">
                    <span className="text-secondary font-bold">3.</span> 
                    Accept the self-signed SSL warning (Advanced {'->'} Proceed).
                  </li>
                  <li className="flex gap-2">
                    <span className="text-secondary font-bold">4.</span> 
                    Click the <strong>Immersive VR</strong> icon on the Digital Twin screen to initialize spatial tracking.
                  </li>
                </ul>
                
                <button 
                  onClick={() => setShowVRModal(false)}
                  className="mt-8 w-full py-3 rounded-lg bg-secondary/20 hover:bg-secondary/30 border border-secondary/50 text-secondary font-bold uppercase tracking-widest transition-all"
                >
                  Acknowledge
                </button>
              </div>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
};

export default DashboardLayout;