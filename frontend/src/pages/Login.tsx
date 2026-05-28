import React from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Activity, User, Lock, Globe } from 'lucide-react';

const Login: React.FC = () => {
  const navigate = useNavigate();

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    navigate('/dashboard');
  };

  return (
    <div className="flex flex-col items-center justify-center min-h-screen bg-background relative overflow-hidden">
      {/* Abstract Background */}
      <div className="absolute inset-0 z-0">
         <div className="absolute top-0 left-1/2 -translate-x-1/2 w-full h-[500px] bg-primary/10 rounded-[100%] blur-[120px]" />
      </div>

      <motion.div 
        className="z-10 w-full max-w-md glass-panel p-8"
        initial={{ opacity: 0, y: 50 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.8, ease: "easeOut" }}
      >
        <div className="flex justify-center mb-8">
          <Activity size={48} className="text-primary neon-text" />
        </div>
        
        <h2 className="text-2xl font-bold text-center mb-2 text-white">System Authorization</h2>
        <p className="text-center text-gray-400 mb-8 text-sm">Access Medical Command Center</p>

        <form onSubmit={handleLogin} className="space-y-6">
          <div className="space-y-2">
            <label className="text-xs text-primary uppercase tracking-wider">Medical ID / Email</label>
            <div className="relative">
              <User className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={18} />
              <input 
                type="text" 
                className="w-full bg-black/30 border border-white/10 rounded-lg py-3 pl-10 pr-4 text-white placeholder-gray-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/50 transition-all"
                placeholder="Enter credentials..."
                required
              />
            </div>
          </div>

          <div className="space-y-2">
            <label className="text-xs text-primary uppercase tracking-wider">Passcode</label>
            <div className="relative">
              <Lock className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={18} />
              <input 
                type="password" 
                className="w-full bg-black/30 border border-white/10 rounded-lg py-3 pl-10 pr-4 text-white placeholder-gray-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/50 transition-all"
                placeholder="••••••••"
                required
              />
            </div>
          </div>

          <button 
            type="submit"
            className="w-full py-3 rounded-lg bg-primary/20 hover:bg-primary/30 border border-primary/50 text-primary font-bold uppercase tracking-widest transition-all hover:shadow-[0_0_20px_rgba(0,240,255,0.4)]"
          >
            Authorize Access
          </button>
        </form>

        <div className="mt-6 flex items-center justify-between">
          <span className="w-1/5 border-b border-white/10"></span>
          <span className="text-xs text-gray-500 uppercase">Secure Auth</span>
          <span className="w-1/5 border-b border-white/10"></span>
        </div>

        <button 
          onClick={handleLogin}
          className="w-full mt-6 py-3 rounded-lg bg-white/5 hover:bg-white/10 border border-white/10 flex items-center justify-center space-x-3 transition-all"
        >
          <Globe size={18} className="text-white" />
          <span className="text-sm font-medium">Continue with Google</span>
        </button>
      </motion.div>
    </div>
  );
};

export default Login;