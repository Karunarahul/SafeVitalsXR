import React, { useState, useEffect } from 'react';
import { Wifi, Battery, Cloud, AlertTriangle, Settings } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const TopBar: React.FC = () => {
  const [time, setTime] = useState(new Date());
  const navigate = useNavigate();

  useEffect(() => {
    const timer = setInterval(() => setTime(new Date()), 1000);
    return () => clearInterval(timer);
  }, []);

  return (
    <div className="w-full h-16 glass-panel flex items-center justify-between px-6 z-50">
      <div className="flex items-center space-x-4">
        <span className="text-xl font-bold neon-text tracking-widest">SafeVitals<span className="text-primary">XR</span></span>
      </div>

      <div className="flex items-center space-x-6 text-gray-300">
        <div className="flex items-center space-x-2">
          <Wifi size={18} className="text-primary" />
          <span className="text-sm">100%</span>
        </div>
        <div className="flex items-center space-x-2">
          <Cloud size={18} className="text-primary" />
          <span className="text-sm">SYNCED</span>
        </div>
        <div className="flex items-center space-x-2">
          <Battery size={18} className="text-success" />
          <span className="text-sm">84%</span>
        </div>
        <div className="text-lg font-mono text-primary neon-text">
          {time.toLocaleTimeString([], { hour12: false })}
        </div>
      </div>

      <div className="flex items-center space-x-4">
        <button 
          onClick={() => navigate('/settings')}
          className="p-2 rounded-full hover:bg-white/10 transition-colors"
        >
          <Settings size={20} className="text-gray-300 hover:text-white" />
        </button>
        <button 
          onClick={() => navigate('/alerts')}
          className="flex items-center space-x-2 bg-danger/20 hover:bg-danger/40 border border-danger/50 text-danger px-4 py-2 rounded-lg transition-all shadow-[0_0_15px_rgba(255,42,42,0.3)] hover:shadow-[0_0_20px_rgba(255,42,42,0.6)]"
        >
          <AlertTriangle size={18} />
          <span className="font-bold tracking-wider uppercase text-sm">Emergency</span>
        </button>
      </div>
    </div>
  );
};

export default TopBar;