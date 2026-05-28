import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Activity, UserCircle, Bell, Brain, History, Settings } from 'lucide-react';

const Sidebar: React.FC = () => {
  const navItems = [
    { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
    { name: 'Live Vitals', path: '/vitals', icon: Activity },
    { name: 'Digital Twin', path: '/twin', icon: UserCircle },
    { name: 'Alerts', path: '/alerts', icon: Bell },
    { name: 'AI Insights', path: '/insights', icon: Brain },
    { name: 'History', path: '/history', icon: History },
    { name: 'Settings', path: '/settings', icon: Settings },
  ];

  return (
    <div className="w-20 lg:w-64 h-full glass-panel flex flex-col py-6 transition-all duration-300 z-40">
      <div className="flex-1 px-4 space-y-4 overflow-y-auto">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.name}
              to={item.path}
              className={({ isActive }) => `
                flex items-center space-x-4 p-3 rounded-xl transition-all duration-300
                ${isActive 
                  ? 'bg-primary/20 text-primary border border-primary/50 shadow-[0_0_15px_rgba(0,240,255,0.2)]' 
                  : 'text-gray-400 hover:bg-white/5 hover:text-white'}
              `}
            >
              <Icon size={24} />
              <span className="hidden lg:block font-medium tracking-wide">{item.name}</span>
            </NavLink>
          );
        })}
      </div>
    </div>
  );
};

export default Sidebar;