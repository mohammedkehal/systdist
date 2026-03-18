import React, { useEffect, useMemo, useState } from 'react';
import './App.css';
import {
  Activity,
  BarChart3,
  ChevronRight,
  History,
  MapPinned,
  Radio,
  Sparkles,
  TrendingUp,
  Video,
  Volume2,
  Wind,
  Zap,
  User,
} from 'lucide-react';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import logo from './assets/logo.png';

const MAX_LOGS = 80;
const POLLUTION_WINDOW = 16;
const TRAFFIC_WINDOW = 16;

const ZONES = ['Centre', 'Agdal', 'Hay Riad', 'Souissi'];

const ROUTES_BY_ZONE = {
  Centre: ['Avenue Mohammed V', 'Avenue Hassan II', 'Place Pietri'],
  Agdal: ['Avenue de France', 'Avenue Ibn Sina', 'Rue Oued Ziz'],
  'Hay Riad': ['Avenue Annakhil', 'Avenue Al Araar', 'Route des Zaers'],
  Souissi: ['Avenue Mohammed VI', 'Route de Casablanca', 'Avenue Mehdi Ben Barka'],
};

const BORDER_COLORS = {
  blue: 'border-blue-500 text-blue-400',
  red: 'border-red-500 text-red-400',
  emerald: 'border-emerald-500 text-emerald-400',
  yellow: 'border-yellow-500 text-yellow-400',
};

function createZoneSnapshot() {
  return {
    totalVehicules: 0,
    zonesCongestionnees: 0,
    etatFeux: 'Standard',
    pollution: 'Acceptable',
    pollutionValue: 398,
    camera: 'Fluide',
    noiseValue: 0,
    graphData: [],
    pollutionData: [],
  };
}

function createInitialZoneState() {
  return Object.fromEntries(ZONES.map((zone) => [zone, createZoneSnapshot()]));
}

function createInitialTrafficByRoute() {
  return Object.fromEntries(
      Object.entries(ROUTES_BY_ZONE).map(([zone, routes]) => [
        zone,
        Object.fromEntries(routes.map((route) => [route, 0])),
      ]),
  );
}

function extractNumber(value) {
  const match = value?.match(/(\d+(?:[.,]\d+)?)/);
  return match ? Number.parseFloat(match[1].replace(',', '.')) : 0;
}

function extractMetricValue(topic, value) {
  if (!value) return 0;

  if (topic === 'smartcity-pollution') {
    const match = value.match(/Taux\s*CO2\s*:\s*(\d+(?:[.,]\d+)?)/i);
    if (match) return Number.parseFloat(match[1].replace(',', '.'));
  }

  if (topic === 'smartcity-traffic') {
    const match = value.match(/Trafic\s*:\s*(\d+(?:[.,]\d+)?)/i);
    if (match) return Number.parseFloat(match[1].replace(',', '.'));
  }

  if (topic === 'smartcity-noise') {
    const decibelsMatch = value.match(/"decibels"\s*:\s*(\d+(?:[.,]\d+)?)/i);
    if (decibelsMatch) return Number.parseFloat(decibelsMatch[1].replace(',', '.'));

    const levelMatch = value.match(/Niveau\s*:\s*(\d+(?:[.,]\d+)?)/i);
    if (levelMatch) return Number.parseFloat(levelMatch[1].replace(',', '.'));
  }

  return extractNumber(value);
}

function extractRouteName(message, zone) {
  if (!message) return null;

  const explicitMatch =
      message.match(/Route\s*:\s*([^\-|,;]+)/i) ||
      message.match(/Avenue\s*:\s*([^\-|,;]+)/i) ||
      message.match(/Rue\s*:\s*([^\-|,;]+)/i);

  if (explicitMatch) {
    return explicitMatch[1].trim();
  }

  const knownRoutes = ROUTES_BY_ZONE[zone] || [];
  const normalizedMessage = message.toLowerCase();

  const found = knownRoutes.find((route) =>
      normalizedMessage.includes(route.toLowerCase()),
  );

  return found || null;
}

function detectSourceTech(topic) {
  if (topic === 'smartcity-traffic') return 'JAX-WS';
  if (topic === 'smartcity-pollution') return 'JAX-RS';
  if (topic === 'smartcity-camera') return 'JAVA RMI';
  if (topic === 'smartcity-noise') return 'Socket TCP';
  if (topic === 'smartcity-alertes') return 'Orchestrateur';
  return 'Systeme';
}

function formatPollutionState(value) {
  if (value >= 500) return 'Critique';
  if (value >= 430) return 'Elevee';
  return 'Acceptable';
}

function normalizeZoneName(zone) {
  if (!zone) return 'Centre';

  const compact = zone
      .replace(/^Zone[-\s]*/i, '')
      .replace(/^Capteur[-\s]*/i, '')
      .replace(/^Rabat[-\s]*/i, '')
      .trim();

  if (/hay\s*riad/i.test(compact)) return 'Hay Riad';
  if (/souissi/i.test(compact)) return 'Souissi';
  if (/agdal/i.test(compact)) return 'Agdal';
  if (/centre|mohammed/i.test(compact)) return 'Centre';

  return ZONES.includes(compact) ? compact : 'Centre';
}

function createPollutionPoint(value, time) {
  return {
    time,
    valeur: Math.round(value),
  };
}

function createTrafficPoint(value, time) {
  return {
    time,
    vehicules: Math.round(value),
  };
}

function KpiCard({ title, value, unit, icon, color, service }) {
  return (
      <div
          className={`relative overflow-hidden rounded-lg border-l-4 bg-[#141820] p-4 shadow-md ${
              BORDER_COLORS[color] || 'border-slate-500 text-slate-400'
          }`}
      >
        <div className="mb-2 flex items-start justify-between">
        <span className="text-[10px] font-bold uppercase tracking-wider text-slate-500">
          {title}
        </span>
          <span className="text-slate-600">{icon}</span>
        </div>

        <div className="flex items-baseline gap-2">
          <span className="font-mono text-2xl font-bold text-white">{value}</span>
          <span className="text-[10px] font-medium uppercase text-slate-600">{unit}</span>
        </div>

        {service ? (
            <div className="absolute bottom-0 right-0 rounded-tl-lg border-l border-t border-slate-800 bg-[#0b0e14] px-2 py-1 font-mono text-[8px] text-slate-500">
              {service}
            </div>
        ) : null}
      </div>
  );
}

function ZoneStatsTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;

  const data = payload[0].payload;

  return (
      <div className="rounded-xl border border-slate-700 bg-[#11151d] p-3 text-xs text-slate-200 shadow-xl">
        <p className="mb-2 font-bold text-white">{label}</p>
        <p>
          Score global : <strong>{data.scoreGlobal}</strong>
        </p>
        <p>
          Trafic : <strong>{data.trafic} vehicules</strong>
        </p>
        <p>
          Pollution : <strong>{data.pollution} ppm</strong>
        </p>
        <p>
          Bruit : <strong>{data.bruit} dB</strong>
        </p>
        <p>
          Alertes : <strong>{data.alertes}</strong>
        </p>
        <p>
          Evenements recus : <strong>{data.totalEvents}</strong>
        </p>
      </div>
  );
}

function RouteTrafficTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;

  const value = payload[0].value;

  return (
      <div className="rounded-xl border border-cyan-800 bg-[#0f172a] p-3 text-xs text-slate-200 shadow-xl">
        <p className="mb-1 font-bold text-white">{label}</p>
        <p>
          Trafic estime : <strong>{value} vehicules</strong>
        </p>
      </div>
  );
}

export default function App() {
  const [selectedZone, setSelectedZone] = useState(ZONES[0]);
  const [logs, setLogs] = useState([]);
  const [zoneSnapshots, setZoneSnapshots] = useState(() => createInitialZoneState());
  const [connectionState, setConnectionState] = useState('Connexion...');
  const [showAuthorsMenu, setShowAuthorsMenu] = useState(false);
  const [trafficByRoute, setTrafficByRoute] = useState(() => createInitialTrafficByRoute());

  useEffect(() => {
    const ws = new WebSocket('ws://localhost:8888');

    ws.onopen = () => setConnectionState('Bus Kafka : En ligne');
    ws.onerror = () => setConnectionState('Bus Kafka : Degrade');
    ws.onclose = () => setConnectionState('Bus Kafka : Hors ligne');

    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      const zone = normalizeZoneName(data.zone || 'Centre');
      const time = new Date().toLocaleTimeString();
      const severity = data.severity || 'low';
      const metricValue = extractMetricValue(data.topic, data.message);
      const routeName = extractRouteName(data.message, zone);
      const recommendation = data.recommandation || '';

      const newEntry = {
        id: `${Date.now()}-${Math.random().toString(16).slice(2, 8)}`,
        time,
        tech: detectSourceTech(data.topic),
        zone,
        message: data.message || '',
        topic: data.topic || 'unknown',
        recommandation: recommendation,
        severity,
        metricValue,
      };

      setLogs((previous) => [newEntry, ...previous].slice(0, MAX_LOGS));

      if (data.topic === 'smartcity-traffic') {
        setTrafficByRoute((previous) => {
          const currentZoneRoutes = previous[zone] || {};
          const updatedZoneRoutes = { ...currentZoneRoutes };

          if (routeName && updatedZoneRoutes[routeName] !== undefined) {
            updatedZoneRoutes[routeName] = Math.round(metricValue);
          } else {
            const knownRoutes = ROUTES_BY_ZONE[zone] || [];
            const weights = [0.5, 0.3, 0.2];

            knownRoutes.forEach((route, index) => {
              const weight = weights[index] || (1 / knownRoutes.length);
              updatedZoneRoutes[route] = Math.round(metricValue * weight);
            });
          }

          return {
            ...previous,
            [zone]: updatedZoneRoutes,
          };
        });
      }

      setZoneSnapshots((previous) => {
        const current = previous[zone] || createZoneSnapshot();
        const next = { ...current };

        if (data.topic === 'smartcity-traffic') {
          next.totalVehicules = metricValue;
          next.zonesCongestionnees =
              metricValue >= 45 ? current.zonesCongestionnees + 1 : current.zonesCongestionnees;
          next.graphData = [
            ...current.graphData.slice(-(TRAFFIC_WINDOW - 1)),
            createTrafficPoint(metricValue, time),
          ];
        }

        if (data.topic === 'smartcity-pollution') {
          next.pollutionValue = metricValue;
          next.pollution = formatPollutionState(metricValue);
          next.pollutionData = [
            ...current.pollutionData.slice(-(POLLUTION_WINDOW - 1)),
            createPollutionPoint(metricValue, time),
          ];
        }

        if (data.topic === 'smartcity-noise') {
          next.noiseValue = metricValue;
        }

        if (data.topic === 'smartcity-alertes' || data.topic === 'smartcity-camera') {
          const lowerMessage = (data.message || '').toLowerCase();

          next.camera = lowerMessage.includes('accident')
              ? 'Accident'
              : lowerMessage.includes('embouteillage')
                  ? 'Congestion'
                  : lowerMessage.includes('arrete') || lowerMessage.includes('arrête')
                      ? 'Vehicule arrete'
                      : 'Surveillance';
        }

        if (data.topic === 'smartcity-alertes' || recommendation) {
          next.etatFeux =
              recommendation.includes('green') || recommendation.includes('signal')
                  ? 'Optimise'
                  : recommendation.includes('detour') || recommendation.includes('redirect')
                      ? 'Prioritaire'
                      : next.etatFeux;
        }

        return {
          ...previous,
          [zone]: next,
        };
      });
    };

    return () => ws.close();
  }, []);

  const currentZoneSnapshot = zoneSnapshots[selectedZone] || createZoneSnapshot();

  const zoneLogs = useMemo(
      () => logs.filter((item) => item.zone === selectedZone),
      [logs, selectedZone],
  );

  const recommendationLogs = useMemo(
      () =>
          zoneLogs
              .filter((item) => item.recommandation && ['medium', 'high', 'critical'].includes(item.severity))
              .slice(0, 6),
      [zoneLogs],
  );

  const zoneChartData = useMemo(
      () =>
          ZONES.map((name) => {
            const snapshot = zoneSnapshots[name] || createZoneSnapshot();
            const zoneLogsForStats = logs.filter((item) => item.zone === name);

            const trafic = Math.round(snapshot.totalVehicules || 0);
            const pollution = Math.round(snapshot.pollutionValue || 0);
            const bruit = Math.round(snapshot.noiseValue || 0);
            const alertes = zoneLogsForStats.filter((item) =>
                ['high', 'critical'].includes(item.severity),
            ).length;

            const totalEvents = zoneLogsForStats.length;

            const traficScore = Math.min(100, trafic * 2);
            const pollutionScore = Math.min(100, Math.max(0, ((pollution - 380) / 150) * 100));
            const bruitScore = Math.min(100, bruit);
            const alertScore = Math.min(100, alertes * 15);

            const scoreGlobal = Math.round(
                (traficScore + pollutionScore + bruitScore + alertScore) / 4,
            );

            return {
              name,
              scoreGlobal,
              trafic,
              pollution,
              bruit,
              alertes,
              totalEvents,
            };
          }),
      [zoneSnapshots, logs],
  );

  const routeChartData = useMemo(() => {
    const routes = trafficByRoute[selectedZone] || {};
    return Object.entries(routes).map(([route, vehicules]) => ({
      route,
      vehicules,
    }));
  }, [trafficByRoute, selectedZone]);

  const latestLog = zoneLogs[0];
  const latestRecommendation = recommendationLogs[0];

  const pollutionTrend =
      currentZoneSnapshot.pollutionData.length > 1
          ? currentZoneSnapshot.pollutionData[currentZoneSnapshot.pollutionData.length - 1].valeur -
          currentZoneSnapshot.pollutionData[currentZoneSnapshot.pollutionData.length - 2].valeur
          : 0;

  const pollutionValues = currentZoneSnapshot.pollutionData.map((item) => item.valeur);
  const pollutionMin = pollutionValues.length ? Math.min(...pollutionValues) : 350;
  const pollutionMax = pollutionValues.length ? Math.max(...pollutionValues) : 520;
  const pollutionSpread = Math.max(1, pollutionMax - pollutionMin);
  const pollutionPadding =
      pollutionValues.length > 1
          ? Math.max(2, Math.min(8, Math.ceil(pollutionSpread * 0.2)))
          : 6;

  const pollutionDomain = [
    Math.max(0, pollutionMin - pollutionPadding),
    pollutionMax + pollutionPadding,
  ];

  function formatSeverityBadge(severity) {
    if (severity === 'critical') {
      return { label: 'ALERTE', className: 'journal-pill journal-pill--alert' };
    }
    if (severity === 'high') {
      return { label: 'SURVEILLANCE', className: 'journal-pill journal-pill--watch' };
    }
    return { label: 'OK', className: 'journal-pill journal-pill--ok' };
  }

  function formatPriority(severity) {
    if (severity === 'critical') return 'Critique';
    if (severity === 'high') return 'Elevee';
    if (severity === 'medium') return 'Moderee';
    return 'Normale';
  }

  return (
      <div className="min-h-screen bg-[#0b0e14] p-6 font-sans text-slate-300">
        <header className="mb-8 flex items-end justify-between gap-4 border-b border-slate-800 pb-4 max-lg:flex-col max-lg:items-start">
          <div className="flex items-center gap-4">
            <img
                src={logo}
                alt="Logo dashboard"
                className="h-14 w-14 rounded-xl bg-white/5 p-1 object-contain"
            />

            <div>
              <h1 className="text-3xl font-bold text-white">Supervision Urbaine Intelligente</h1>
              <p className="text-slate-400">
                Vue multi-zones en temps reel pour le trafic, la pollution, le bruit et les alertes
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="flex items-center gap-2 rounded border border-slate-800 bg-[#1a1f29] px-3 py-1.5">
              <Radio
                  className={`h-4 w-4 ${
                      connectionState.includes('En ligne')
                          ? 'animate-pulse text-emerald-500'
                          : 'text-yellow-500'
                  }`}
              />
              <span className="text-[10px] font-bold uppercase tracking-widest text-slate-400">
              {connectionState}
            </span>
            </div>

            <div className="relative">
              <button
                  onClick={() => setShowAuthorsMenu((prev) => !prev)}
                  className="flex h-10 w-10 items-center justify-center rounded-full border border-slate-700 bg-[#11151d] text-white transition hover:border-cyan-400 hover:bg-[#151b26]"
              >
                <User className="h-5 w-5" />
              </button>

              {showAuthorsMenu && (
                  <div className="absolute right-0 z-50 mt-2 w-72 rounded-2xl border border-slate-700 bg-[#11151d] p-4 shadow-2xl">
                    <p className="mb-3 text-sm font-semibold text-cyan-300">Réalisateurs du projet</p>

                    <div className="space-y-2 text-sm text-slate-200">
                      <div className="rounded-lg bg-slate-800/60 px-3 py-2">Mohammed KEHAL</div>
                      <div className="rounded-lg bg-slate-800/60 px-3 py-2">Zineb CHAFIK</div>
                      <div className="rounded-lg bg-slate-800/60 px-3 py-2">Yahya MORABET</div>
                    </div>
                  </div>
              )}
            </div>
          </div>
        </header>

        <section className="mb-6 rounded-2xl border border-slate-800 bg-[#141820] p-4 shadow-xl">
          <div className="mb-3 flex items-center gap-2 text-sm font-semibold text-white">
            <MapPinned size={16} className="text-cyan-400" />
            Selection de zone
          </div>

          <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
            {ZONES.map((zone) => {
              const active = zone === selectedZone;

              return (
                  <button
                      key={zone}
                      type="button"
                      onClick={() => setSelectedZone(zone)}
                      className={`rounded-2xl border px-4 py-3 text-left transition ${
                          active
                              ? 'border-cyan-400 bg-cyan-500/10 text-white shadow-[0_0_0_1px_rgba(34,211,238,0.15)]'
                              : 'border-slate-800 bg-[#0f141c] text-slate-400 hover:border-slate-700 hover:text-slate-200'
                      }`}
                  >
                    <strong className="block text-sm">{zone}</strong>
                  </button>
              );
            })}
          </div>
        </section>

        <div className="mb-6 grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-5">
          <KpiCard
              title={`Flux vehicules - ${selectedZone}`}
              value={currentZoneSnapshot.totalVehicules}
              unit="vehicules"
              icon={<Activity size={18} />}
              color="blue"
              service="JAX-WS"
          />

          <KpiCard
              title={`Qualite de l air - ${selectedZone}`}
              value={currentZoneSnapshot.pollution}
              unit={`${Math.round(currentZoneSnapshot.pollutionValue)} ppm`}
              icon={<Wind size={18} />}
              color={currentZoneSnapshot.pollution === 'Critique' ? 'red' : 'emerald'}
              service="JAX-RS"
          />

          <KpiCard
              title={`Cameras securite - ${selectedZone}`}
              value={currentZoneSnapshot.camera}
              unit="Vision IA"
              icon={<Video size={18} />}
              color={currentZoneSnapshot.camera === 'Accident' ? 'red' : 'blue'}
              service="RMI"
          />

          <KpiCard
              title={`Etat des feux - ${selectedZone}`}
              value={currentZoneSnapshot.etatFeux}
              unit="Mode"
              icon={<Zap size={18} />}
              color="yellow"
              service="JAX-RPC"
          />

          <KpiCard
              title={`Niveau sonore - ${selectedZone}`}
              value={Math.round(currentZoneSnapshot.noiseValue || 0)}
              unit="dB"
              icon={<Volume2 size={18} />}
              color="red"
              service="TCP"
          />
        </div>

        <div className="mb-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
          <div className="h-[300px] rounded-lg border border-slate-800 bg-[#141820] p-4 shadow-xl">
            <h3 className="mb-4 flex items-center gap-2 text-sm font-bold text-white">
              <TrendingUp size={16} className="text-blue-400" />
              Evolution du trafic - {selectedZone}
            </h3>

            <ResponsiveContainer width="100%" height="85%">
              <AreaChart data={currentZoneSnapshot.graphData}>
                <CartesianGrid stroke="#2d3748" strokeDasharray="3 3" />
                <XAxis dataKey="time" stroke="#718096" fontSize={10} />
                <YAxis stroke="#718096" fontSize={10} />
                <Tooltip contentStyle={{ backgroundColor: '#1a1f29', border: 'none' }} />
                <Area
                    type="monotone"
                    dataKey="vehicules"
                    stroke="#3182ce"
                    fill="#3182ce"
                    fillOpacity={0.2}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>

          <div className="h-[300px] rounded-lg border border-slate-800 bg-[#141820] p-4 shadow-xl">
            <h3 className="mb-4 flex items-center gap-2 text-sm font-bold text-white">
              <BarChart3 size={16} className="text-purple-400" />
              Activite comparee des 4 zones
            </h3>

            <ResponsiveContainer width="100%" height="85%">
              <BarChart data={zoneChartData}>
                <CartesianGrid stroke="#2d3748" strokeDasharray="3 3" />
                <XAxis dataKey="name" stroke="#718096" fontSize={10} />
                <YAxis domain={[0, 100]} stroke="#718096" fontSize={10} />
                <Tooltip content={<ZoneStatsTooltip />} />
                <Bar dataKey="scoreGlobal" fill="#805ad5" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="mb-6 h-[340px] rounded-2xl border border-cyan-900/40 bg-[#101722] p-5 shadow-xl">
          <h3 className="mb-4 flex items-center gap-2 text-sm font-bold text-white">
            <BarChart3 size={16} className="text-cyan-400" />
            Trafic detaille par route - {selectedZone}
          </h3>

          <ResponsiveContainer width="100%" height="85%">
            <BarChart
                data={routeChartData}
                layout="vertical"
                margin={{ top: 10, right: 20, left: 40, bottom: 10 }}
            >
              <CartesianGrid stroke="#1f2a37" strokeDasharray="4 4" />
              <XAxis type="number" stroke="#94a3b8" fontSize={11} />
              <YAxis type="category" dataKey="route" stroke="#94a3b8" fontSize={11} width={140} />
              <Tooltip content={<RouteTrafficTooltip />} />
              <Bar dataKey="vehicules" fill="#06b6d4" radius={[0, 10, 10, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="mb-6 rounded-lg border border-slate-800 bg-[#141820] p-4 shadow-xl">
          <div className="mb-4 flex items-start justify-between gap-4">
            <div>
              <h3 className="mb-1 flex items-center gap-2 text-sm font-bold text-white">
                <Wind size={16} className="text-emerald-400" />
                Qualite de l air en continu - {selectedZone}
              </h3>
              <p className="text-xs text-slate-500">
                Chaque zone conserve sa propre serie temporelle de mesures pollution.
              </p>
            </div>

            <div className="pollution-live-badge">
              <span>{Math.round(currentZoneSnapshot.pollutionValue)} ppm</span>
              <small className={pollutionTrend >= 0 ? 'text-rose-400' : 'text-emerald-400'}>
                {pollutionTrend >= 0 ? '+' : ''}
                {Math.round(pollutionTrend)} ppm
              </small>
            </div>
          </div>

          <div className="h-[260px]">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={currentZoneSnapshot.pollutionData}>
                <defs>
                  <linearGradient id="pollutionFlow" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#34d399" stopOpacity={0.34} />
                    <stop offset="95%" stopColor="#34d399" stopOpacity={0.04} />
                  </linearGradient>
                </defs>

                <CartesianGrid stroke="#2d3748" strokeDasharray="3 3" />
                <XAxis dataKey="time" stroke="#718096" fontSize={10} />
                <YAxis domain={pollutionDomain} stroke="#718096" fontSize={10} tickCount={5} />
                <Tooltip
                    contentStyle={{
                      backgroundColor: '#1a1f29',
                      border: 'none',
                      borderRadius: 16,
                    }}
                />
                <Area
                    type="monotone"
                    dataKey="valeur"
                    stroke="#34d399"
                    fill="url(#pollutionFlow)"
                    strokeWidth={2.5}
                    fillOpacity={1}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-6 lg:grid-cols-[1.5fr_1fr]">
          <div className="rounded-lg border border-slate-800 bg-[#141820] shadow-xl">
            <div className="journal-head">
              <div>
                <h3 className="text-sm font-semibold text-white">Journal distribue - {selectedZone}</h3>
                <p className="text-xs text-slate-500">
                  Tous les evenements affiches ici sont filtres sur la zone selectionnee.
                </p>
              </div>

              {latestLog ? (
                  <div className="journal-last-chip">
                    <span>Dernier signal</span>
                    <strong>{latestLog.tech}</strong>
                  </div>
              ) : null}
            </div>

            <div className="journal-scroll">
              {zoneLogs.map((log, index) => (
                  <article key={log.id} className={`journal-item ${index === 0 ? 'journal-item--latest' : ''}`}>
                    <div className="journal-item__meta">
                      <div>
                        <strong>{log.tech}</strong>
                        <span>{log.zone}</span>
                      </div>

                      <div className="journal-item__side">
                        <small>{log.time}</small>
                        <span className={formatSeverityBadge(log.severity).className}>
                      {formatSeverityBadge(log.severity).label}
                    </span>
                      </div>
                    </div>

                    <p>{log.message}</p>
                  </article>
              ))}
            </div>
          </div>

          <div className="recommendation-panel">
            <div className="recommendation-panel__hero">
              <div>
              <span className="recommendation-panel__eyebrow">
                <Sparkles size={14} />
                Decision support
              </span>
                <h3>Recommandations - {selectedZone}</h3>
              </div>

              {latestRecommendation ? (
                  <span className="recommendation-panel__status">
                Priorite: {formatPriority(latestRecommendation.severity)}
              </span>
              ) : (
                  <span className="recommendation-panel__status">Veille active</span>
              )}
            </div>

            {latestRecommendation ? (
                <div className="recommendation-highlight">
                  <div className="recommendation-highlight__top">
                    <div>
                      <span>Action principale</span>
                      <strong>{latestRecommendation.tech}</strong>
                    </div>
                    <small>{latestRecommendation.time}</small>
                  </div>

                  <p>{latestRecommendation.recommandation}</p>

                  <div className="recommendation-highlight__footer">
                    <span>Zone: {latestRecommendation.zone}</span>
                    <span>Cible: Actionneur JAX-RPC</span>
                  </div>
                </div>
            ) : (
                <div className="recommendation-empty">
                  <History size={18} />
                  <p>Aucune recommandation critique pour cette zone pour le moment.</p>
                </div>
            )}

            <div className="recommendation-list">
              {recommendationLogs.slice(0, 4).map((alert) => (
                  <div
                      key={alert.id}
                      className={
                        ['high', 'critical'].includes(alert.severity)
                            ? 'recommendation-item recommendation-item--alert'
                            : 'recommendation-item'
                      }
                  >
                    <div className="recommendation-item__head">
                      <div>
                        <strong>{alert.tech}</strong>
                        <span>{alert.zone}</span>
                      </div>
                      <ChevronRight size={16} />
                    </div>

                    <p>{alert.recommandation}</p>
                    <small>{alert.time}</small>
                  </div>
              ))}
            </div>
          </div>
        </div>
      </div>
  );
}