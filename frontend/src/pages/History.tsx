import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';

const History: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="p-6 h-full">
        <h1 className="text-3xl font-bold text-white uppercase tracking-widest mb-6">Patient History</h1>
        <div className="glass-panel p-6 h-[80%] flex items-center justify-center text-gray-500">
           Data vault synchronization in progress...
        </div>
      </div>
    </DashboardLayout>
  );
};

export default History;