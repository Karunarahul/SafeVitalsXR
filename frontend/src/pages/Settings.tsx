import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';

const Settings: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="p-6 h-full">
        <h1 className="text-3xl font-bold text-white uppercase tracking-widest mb-6">System Settings</h1>
        <div className="glass-panel p-6 max-w-2xl">
           <div className="space-y-4">
             <div className="flex justify-between items-center py-3 border-b border-white/10">
                <span className="text-white">VR Spatial Tracking</span>
                <input type="checkbox" defaultChecked className="toggle-checkbox" />
             </div>
             <div className="flex justify-between items-center py-3 border-b border-white/10">
                <span className="text-white">Real-time Cloud Sync</span>
                <input type="checkbox" defaultChecked className="toggle-checkbox" />
             </div>
             <div className="flex justify-between items-center py-3">
                <span className="text-white">Emergency Override Protocol</span>
                <button className="px-4 py-1 bg-danger/20 text-danger border border-danger/50 rounded">LOCKED</button>
             </div>
           </div>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default Settings;