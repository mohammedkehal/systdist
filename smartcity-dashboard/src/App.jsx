import React, { useState, useEffect } from 'react';
import { Activity, AlertTriangle, MapPin, Info, History, Radio, BarChart3, TrendingUp } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, AreaChart, Area } from 'recharts';

const KpiCard = ({ title, value, unit, icon, color }) => {
  const borderColors = {
    blue: "border-blue-500 text-blue-400",
    red: "border-red-500 text-red-400",
    emerald: "border-emerald-500 text-emerald-400",
    purple: "border-purple-500 text-purple-400"
  };
  return (
      <div className={`bg-[#141820] p-4 rounded-lg border-l-4 ${borderColors[color] || 'border-slate-500'} shadow-md`}>
        <div className="flex justify-between items-start mb-2">
          <span className="text-[10px] text-slate-500 uppercase font-bold tracking-wider">{title}</span>
          <span className="text-slate-600">{icon}</span>
        </div>
        <div className="flex items-baseline gap-2">
          <span className="text-2xl font-bold text-white font-mono">{value}</span>
          <span className="text-[10px] text-slate-600 uppercase font-medium">{unit}</span>
        </div>
      </div>
  );
};

export default function App() {
  const [logs, setLogs] = useState([]);
  const [zoneStats, setZoneStats] = useState({});
  const [graphData, setGraphData] = useState([]); // Pour le graphique temporel
  const [stats, setStats] = useState({
    totalVehicules: 0,
    zonesCongestionnees: 0,
    etatFeux: "Standard"
  });

  useEffect(() => {
    const ws = new WebSocket("ws://localhost:8888");

    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      const timestamp = new Date().toLocaleTimeString();
      const newEntry = { id: Date.now(), time: timestamp, ...data };

      // 1. Mise à jour de l'historique (Logs)
      setLogs(prev => [newEntry, ...prev.slice(0, 15)]);

      // 2. Traitement des statistiques de Trafic
      if (data.topic === "smartcity-traffic") {
        const nb = parseInt(data.message.match(/\d+/) || 0);

        // Mise à jour KPI
        setStats(s => ({
          ...s,
          totalVehicules: nb,
          zonesCongestionnees: nb > 40 ? s.zonesCongestionnees + 1 : s.zonesCongestionnees
        }));

        // Mise à jour Graphique Temporel
        setGraphData(prev => [...prev.slice(-9), { time: timestamp, vehicules: nb }]);

        // Mise à jour Statistiques par Zone (Cahier des charges)
        if (data.zone) {
          setZoneStats(prev => ({
            ...prev,
            [data.zone]: (prev[data.zone] || 0) + 1
          }));
        }
      }

      // 3. État des feux via recommandations (JAX-RPC / Kafka)
      if (data.recommandation) {
        setStats(s => ({ ...s, etatFeux: data.recommandation.includes("feu") ? "Optimisé" : "Urgence" }));
      }
    };

    return () => ws.close();
  }, []);

  // Préparation des données pour le graphique en barres des zones
  const zoneChartData = Object.keys(zoneStats).map(name => ({
    name: name.split('-').pop(), // Prend la fin du nom de la zone pour plus de clarté
    activite: zoneStats[name]
  }));

  return (
      <div className="min-h-screen bg-[#0b0e14] text-slate-300 p-6 font-sans">
        <header className="mb-8 flex justify-between items-end border-b border-slate-800 pb-4">
          <div>
            <h1 className="text-2xl font-bold text-white tracking-tight">Supervision Urbaine Intelligente</h1>
            <p className="text-slate-500 text-sm">Rabat Smart City | Master 2I2S Dashboard [cite: 2, 3]</p>
          </div>
          <div className="flex items-center gap-2 bg-[#1a1f29] px-3 py-1.5 rounded border border-slate-800">
            <Radio className="w-4 h-4 text-emerald-500 animate-pulse" />
            <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Flux Kafka Actif</span>
          </div>
        </header>

        {/* KPI SECTION */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <KpiCard title="Trafic Temps Réel" value={stats.totalVehicules} unit="véhicules" icon={<Activity size={18}/>} color="blue" />
          <KpiCard title="Zones Congestionnées" value={stats.zonesCongestionnees} unit="alertes" icon={<AlertTriangle size={18}/>} color="red" />
          <KpiCard title="État des Feux" value={stats.etatFeux} unit="Mode" icon={<TrendingUp size={18}/>} color="emerald" />
          <KpiCard title="Capteurs Actifs" value="4" unit="Connectés" icon={<MapPin size={18}/>} color="purple" />
        </div>

        {/* GRAPH SECTION (Nouveau : Statistiques visuelles) */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
          <div className="bg-[#141820] p-4 rounded-lg border border-slate-800 shadow-xl h-[300px]">
            <h3 className="text-sm font-bold text-white mb-4 flex items-center gap-2">
              <TrendingUp size={16} className="text-blue-400" /> Évolution du Trafic (Global)
            </h3>
            <ResponsiveContainer width="100%" height="85%">
              <AreaChart data={graphData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#2d3748" />
                <XAxis dataKey="time" stroke="#718096" fontSize={10} />
                <YAxis stroke="#718096" fontSize={10} />
                <Tooltip contentStyle={{ backgroundColor: '#1a1f29', border: 'none' }} />
                <Area type="monotone" dataKey="vehicules" stroke="#3182ce" fill="#3182ce" fillOpacity={0.2} />
              </AreaChart>
            </ResponsiveContainer>
          </div>

          <div className="bg-[#141820] p-4 rounded-lg border border-slate-800 shadow-xl h-[300px]">
            <h3 className="text-sm font-bold text-white mb-4 flex items-center gap-2">
              <BarChart3 size={16} className="text-purple-400" /> Statistiques d'Activité par Zone [cite: 65]
            </h3>
            <ResponsiveContainer width="100%" height="85%">
              <BarChart data={zoneChartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#2d3748" />
                <XAxis dataKey="name" stroke="#718096" fontSize={10} />
                <YAxis stroke="#718096" fontSize={10} />
                <Tooltip contentStyle={{ backgroundColor: '#1a1f29', border: 'none' }} />
                <Bar dataKey="activite" fill="#805ad5" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* TABLES & RECO SECTION */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 bg-[#141820] rounded-lg border border-slate-800 shadow-xl overflow-hidden">
            <div className="p-4 border-b border-slate-800 bg-[#1a1f29]">
              <h3 className="font-semibold text-white flex items-center gap-2 text-sm">Journal du Trafic en Temps Réel [cite: 62]</h3>
            </div>
            <table className="w-full text-left text-xs">
              <thead className="bg-[#0b0e14] text-slate-500 uppercase">
              <tr>
                <th className="px-6 py-3">Zone / Route [cite: 63]</th>
                <th className="px-6 py-3">Donnée brute</th>
                <th className="px-6 py-3">État</th>
              </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
              {logs.map((log) => (
                  <tr key={log.id} className="hover:bg-slate-800/30">
                    <td className="px-6 py-4 font-bold text-slate-200">{log.zone}</td>
                    <td className="px-6 py-4 text-blue-400 font-mono">{log.message}</td>
                    <td className="px-6 py-4">
                    <span className={`px-2 py-0.5 rounded text-[9px] font-bold border ${log.recommandation ? 'bg-red-900/40 text-red-400 border-red-500' : 'bg-emerald-900/40 text-emerald-400 border-emerald-500'}`}>
                      {log.recommandation ? 'CONGESTION' : 'FLUIDE'} [cite: 37, 63]
                    </span>
                    </td>
                  </tr>
              ))}
              </tbody>
            </table>
          </div>

          <div className="bg-[#141820] rounded-lg border border-slate-800 shadow-xl p-4">
            <h3 className="font-semibold text-white flex items-center gap-2 text-sm mb-4"><History size={16} className="text-purple-400"/> Recommandations Système [cite: 35, 66]</h3>
            <div className="space-y-3">
              {logs.filter(l => l.recommandation).slice(0, 5).map(alert => (
                  <div key={alert.id} className="p-3 bg-[#1a1f29] border-l-4 border-red-600 rounded shadow-sm">
                    <div className="flex justify-between text-[10px] mb-1">
                      <span className="text-red-500 font-bold uppercase tracking-tighter">⚠️ Alerte Critique</span>
                      <span className="text-slate-500">{alert.time}</span>
                    </div>
                    <p className="text-[11px] text-white leading-relaxed">{alert.recommandation} [cite: 39, 67]</p>
                  </div>
              ))}
            </div>
          </div>
        </div>
      </div>
  );
}