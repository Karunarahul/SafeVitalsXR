import React from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';

const AIInsights: React.FC = () => {
  return (
    <DashboardLayout>
      <div className="p-6 h-full flex flex-col items-center justify-center text-center">
        <h1 className="text-4xl font-bold text-secondary neon-text uppercase tracking-widest mb-4">AI Diagnostics</h1>
        <p className="text-gray-400 max-w-lg">Predictive health models are currently analyzing patient telemetry. Estimated time to completion: 02:14.</p>
        <div className="mt-8 w-16 h-16 border-4 border-secondary border-t-transparent rounded-full animate-spin" />
      </div>
    </DashboardLayout>
  );
};

export default AIInsights;