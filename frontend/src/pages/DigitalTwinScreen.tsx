import React, { useRef, useState, useEffect } from 'react';
import DashboardLayout from '../components/layout/DashboardLayout';
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, Environment, Float, Sparkles, Html, useFBX, useAnimations } from '@react-three/drei';
import * as THREE from 'three';
import { motion } from 'framer-motion';
import { Activity, Heart, Brain, Droplet } from 'lucide-react';

const RealHumanModel: React.FC<{
  vitalState: 'normal' | 'alert' | 'critical';
  onSelectRegion: (region: string) => void;
}> = ({ vitalState, onSelectRegion }) => {
  const fbx = useFBX('/models/Breathing_Idle.fbx');
  const group = useRef<THREE.Group>(null);
  const { actions } = useAnimations(fbx.animations, fbx);
  
  const getGlowColor = () => {
    if (vitalState === 'alert') return '#FFD700';
    if (vitalState === 'critical') return '#FF2A2A';
    return '#00F0FF';
  };

  useEffect(() => {
    // Play the idle breathing animation if it exists
    const actionNames = Object.keys(actions);
    if (actionNames.length > 0) {
      actions[actionNames[0]]?.reset().fadeIn(0.5).play();
    }
    
    // Apply futuristic holographic material to the FBX meshes
    fbx.traverse((child) => {
      if ((child as THREE.Mesh).isMesh) {
         const mesh = child as THREE.Mesh;
         mesh.material = new THREE.MeshStandardMaterial({
           color: getGlowColor(),
           wireframe: true,
           emissive: getGlowColor(),
           emissiveIntensity: vitalState === 'normal' ? 0.3 : 0.8,
           transparent: true,
           opacity: 0.6
         });
      }
    });
  }, [fbx, actions, vitalState]);

  useFrame((state) => {
    if (group.current) {
      group.current.rotation.y = Math.sin(state.clock.elapsedTime * 0.2) * 0.1;
    }
  });

  return (
    <group ref={group} position={[0, -3.5, 0]} onClick={() => onSelectRegion('Patient Body')} onPointerOver={() => (document.body.style.cursor = 'pointer')} onPointerOut={() => (document.body.style.cursor = 'auto')}>
      <primitive object={fbx} scale={0.035} />
      
      {/* Heart Node (Pulsing inside Torso) */}
      <mesh position={[-0.2, 4.0, 0.5]}>
        <sphereGeometry args={[0.3, 16, 16]} />
        <meshStandardMaterial color="#FF2A2A" emissive="#FF2A2A" emissiveIntensity={1} />
        {vitalState !== 'normal' && (
          <Html position={[1.5, 0, 0]} center>
             <div className="bg-danger/20 border border-danger p-2 rounded-lg backdrop-blur-md text-white text-xs whitespace-nowrap animate-pulse">
               <Heart size={12} className="inline mr-1 text-danger" /> Anomaly Detected
             </div>
          </Html>
        )}
      </mesh>
    </group>
  );
};

const DigitalTwinScreen: React.FC = () => {
  const [selectedRegion, setSelectedRegion] = useState<string | null>(null);

  return (
    <DashboardLayout>
      <div className="relative w-full h-full flex">
        {/* 3D Canvas */}
        <div className="absolute inset-0 z-0">
          <Canvas camera={{ position: [0, 0, 10], fov: 50 }}>
            <ambientLight intensity={0.5} />
            <pointLight position={[10, 10, 10]} intensity={2} color="#00F0FF" />
            <pointLight position={[-10, -10, -10]} intensity={1.5} color="#8A2BE2" />
            <Environment preset="night" />
            
            <Float speed={2} rotationIntensity={0.1} floatIntensity={0.2}>
              <React.Suspense fallback={
                <Html center><div className="text-primary neon-text tracking-widest uppercase">Loading Digital Twin...</div></Html>
              }>
                <RealHumanModel vitalState="normal" onSelectRegion={setSelectedRegion} />
              </React.Suspense>
            </Float>

            <Sparkles count={150} scale={12} size={3} speed={0.4} opacity={0.5} color="#00F0FF" />
            
            <OrbitControls enableZoom={true} enablePan={false} autoRotate autoRotateSpeed={0.5} target={[0, 0, 0]} />
          </Canvas>
        </div>

        {/* UI Overlay */}
        <div className="z-10 w-full h-full pointer-events-none p-6 flex flex-col justify-between">
          <header className="pointer-events-auto">
            <h1 className="text-3xl font-bold neon-text tracking-widest uppercase">Digital Twin</h1>
            <p className="text-primary/70 tracking-wider text-sm mt-1">Interactive 3D Biometric Mapping</p>
          </header>

          {/* Contextual Side Panel */}
          {selectedRegion && (
            <motion.div 
              className="absolute right-6 top-1/4 w-80 glass-panel p-6 pointer-events-auto border-l-4 border-l-primary"
              initial={{ opacity: 0, x: 50 }}
              animate={{ opacity: 1, x: 0 }}
            >
              <div className="flex justify-between items-start mb-4">
                <h2 className="text-xl font-bold text-white uppercase tracking-widest">{selectedRegion}</h2>
                <button onClick={() => setSelectedRegion(null)} className="text-gray-400 hover:text-white">✕</button>
              </div>
              
              <div className="space-y-4">
                <div className="bg-black/40 p-3 rounded-lg border border-white/10 flex items-center justify-between">
                  <div className="flex items-center gap-2"><Activity size={16} className="text-primary" /> <span className="text-sm text-gray-300">Status</span></div>
                  <span className="text-success font-bold text-sm">OPTIMAL</span>
                </div>
                <div className="bg-black/40 p-3 rounded-lg border border-white/10 flex items-center justify-between">
                  <div className="flex items-center gap-2"><Droplet size={16} className="text-primary" /> <span className="text-sm text-gray-300">Perfusion</span></div>
                  <span className="text-white font-bold text-sm">98%</span>
                </div>
                <div className="bg-black/40 p-3 rounded-lg border border-white/10 flex items-center justify-between">
                  <div className="flex items-center gap-2"><Brain size={16} className="text-secondary" /> <span className="text-sm text-gray-300">Neural Sync</span></div>
                  <span className="text-white font-bold text-sm">99.9%</span>
                </div>
              </div>
            </motion.div>
          )}

          <div className="absolute bottom-6 left-1/2 -translate-x-1/2 bg-black/50 backdrop-blur px-6 py-3 rounded-full border border-white/10 flex gap-8 pointer-events-auto">
             <div className="flex flex-col items-center"><span className="text-xs text-gray-400 uppercase">Rotation</span><span className="text-white font-bold">Auto</span></div>
             <div className="flex flex-col items-center"><span className="text-xs text-gray-400 uppercase">Mode</span><span className="text-primary font-bold">Hologram</span></div>
             <div className="flex flex-col items-center"><span className="text-xs text-gray-400 uppercase">Overlays</span><span className="text-white font-bold">Vitals</span></div>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default DigitalTwinScreen;