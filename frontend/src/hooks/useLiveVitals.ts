import { useEffect, useState } from 'react';
import { supabase } from '../lib/supabase';

export interface VitalsData {
  heart_rate: number;
  spo2: number;
  temperature: number;
  motion: string;
}

export function useLiveVitals(patientId: string) {
  const [vitals, setVitals] = useState<VitalsData>({
    heart_rate: 72,
    spo2: 98,
    temperature: 36.7,
    motion: 'normal'
  });

  useEffect(() => {
    // Initial fetch
    const fetchLatest = async () => {
      const { data, error } = await supabase
        .from('live_vitals')
        .select('*')
        .eq('patient_id', patientId)
        .order('timestamp', { ascending: false })
        .limit(1)
        .single();
        
      if (data && !error) {
        setVitals({
          heart_rate: data.heart_rate,
          spo2: data.spo2,
          temperature: parseFloat(data.temperature),
          motion: data.motion
        });
      }
    };

    fetchLatest();

    // Subscribe to realtime changes
    const channel = supabase
      .channel('public:live_vitals')
      .on(
        'postgres_changes',
        {
          event: 'INSERT',
          schema: 'public',
          table: 'live_vitals',
          filter: `patient_id=eq.${patientId}`,
        },
        (payload) => {
          const newData = payload.new;
          setVitals({
            heart_rate: newData.heart_rate,
            spo2: newData.spo2,
            temperature: parseFloat(newData.temperature),
            motion: newData.motion
          });
        }
      )
      .subscribe();

    return () => {
      supabase.removeChannel(channel);
    };
  }, [patientId]);

  return vitals;
}