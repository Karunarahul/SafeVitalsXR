import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Activity } from 'lucide-react';

const Splash: React.FC = () => {
  const navigate = useNavigate();

  useEffect(() => {
    const timer = setTimeout(() => {
      navigate('/login');
    }, 4000);
    return () => clearTimeout(timer);
  }, [navigate]);

  return (
    <div className="flex flex-col items-center justify-center min-h-screen bg-background relative overflow-hidden">
      {/* Background Particles Placeholder */}
      <div className="absolute inset-0 z-0 opacity-20">
        <div className="absolute top-1/4 left-1/4 w-32 h-32 bg-primary rounded-full blur-[100px]" />
        <div className="absolute bottom-1/4 right-1/4 w-32 h-32 bg-secondary rounded-full blur-[100px]" />
      </div>

      <motion.div
        initial={{ scale: 0.5, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        transition={{ duration: 1.5, ease: "easeOut" }}
        className="z-10 flex flex-col items-center"
      >
        <motion.div 
          animate={{ 
            rotateY: [0, 360],
          }}
          transition={{ duration: 4, repeat: Infinity, ease: "linear" }}
        >
          <Activity size={80} className="text-primary drop-shadow-[0_0_15px_rgba(0,240,255,0.8)] mb-6" />
        </motion.div>
        
        <motion.h1 
          className="text-5xl font-bold text-white tracking-widest neon-text uppercase"
          initial={{ y: 20, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          transition={{ delay: 0.5, duration: 1 }}
        >
          SafeVitals <span className="text-primary">AI</span>
        </motion.h1>

        <motion.p
          className="mt-4 text-gray-400 tracking-widest text-sm"
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 1.5, duration: 1 }}
        >
          INITIALIZING MEDICAL HOLOGRAM SYSTEM...
        </motion.p>
        
        {/* Loading Bar */}
        <motion.div 
          className="mt-8 w-64 h-1 bg-white/10 rounded-full overflow-hidden"
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 1 }}
        >
          <motion.div 
            className="h-full bg-primary shadow-[0_0_10px_rgba(0,240,255,0.8)]"
            initial={{ width: "0%" }}
            animate={{ width: "100%" }}
            transition={{ delay: 1, duration: 2.5, ease: "easeInOut" }}
          />
        </motion.div>
      </motion.div>
    </div>
  );
};

export default Splash;