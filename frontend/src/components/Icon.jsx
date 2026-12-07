const iconShapes = {
  shield: <><path d="M12 3 20 6v5.8c0 5-3.4 8.6-8 10.7-4.6-2.1-8-5.7-8-10.7V6l8-3Z" /><path d="m9 12 2 2 4-4" /></>,
  menu: <><path d="M4 7h16M4 12h16M4 17h16" /></>,
  close: <><path d="m6 6 12 12M18 6 6 18" /></>,
  globe: <><circle cx="12" cy="12" r="9" /><path d="M3 12h18M12 3a15 15 0 0 1 0 18M12 3a15 15 0 0 0 0 18" /></>,
  bell: <><path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9" /><path d="M10 21h4" /></>,
  home: <><path d="m3 10 9-7 9 7" /><path d="M5 9v11h14V9M9 20v-6h6v6" /></>,
  dashboard: <><rect x="3" y="3" width="7" height="7" rx="1" /><rect x="14" y="3" width="7" height="7" rx="1" /><rect x="14" y="14" width="7" height="7" rx="1" /><rect x="3" y="14" width="7" height="7" rx="1" /></>,
  reportEmergency: <><path d="M12 3v8m0 4v.01" /><path d="M10 3h4M5.5 6.5l1.5 1.5M18.5 6.5 17 8" /><path d="M5 13a7 7 0 1 0 14 0" /><path d="M4 19h16" /></>,
  clipboard: <><rect x="5" y="4" width="14" height="17" rx="2" /><path d="M9 4.5h6a1.5 1.5 0 0 0-3-1.5h0a1.5 1.5 0 0 0-3 1.5ZM8 10h8m-8 4h8m-8 4h5" /></>,
  users: <><path d="M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" /><circle cx="10" cy="7" r="4" /><path d="M20 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" /></>,
  user: <><circle cx="12" cy="8" r="4" /><path d="M5 21a7 7 0 0 1 14 0" /></>,
  arrow: <><path d="M5 12h14M13 6l6 6-6 6" /></>,
  arrowUpRight: <><path d="M7 17 17 7M8 7h9v9" /></>,
  sun: <><circle cx="12" cy="12" r="4" /><path d="M12 2v2m0 16v2M4.93 4.93l1.42 1.42m11.3 11.3 1.42 1.42M2 12h2m16 0h2M4.93 19.07l1.42-1.42m11.3-11.3 1.42-1.42" /></>,
  moon: <><path d="M20.2 15.1A8.4 8.4 0 0 1 8.9 3.8 8.7 8.7 0 1 0 20.2 15.1Z" /></>,
  flood: <><path d="M12 3.5C9.3 7.1 6 10.3 6 14a6 6 0 0 0 12 0c0-3.7-3.3-6.9-6-10.5Z" /><path d="M4 20c1.3-.8 2.7-.8 4 0s2.7.8 4 0 2.7-.8 4 0 2.7.8 4 0" /></>,
  fire: <><path d="M13.5 3.5c.8 3.3-1 4.7-2.4 6.3-1.1 1.2-1.8 2.2-1.6 3.8-1.2-.8-1.8-2-1.8-3.4C5.2 12.7 5 15.1 6 17.2a6.5 6.5 0 0 0 12 0c1.5-3.8-.4-9.3-4.5-13.7Z" /><path d="M12.1 14.5c-1.8 1.7-2 3.4-.4 4.5a2.5 2.5 0 0 0 4-.9c.7-1.7-.1-3.5-1.4-4.8-.3 1.1-1 1.5-2.2 1.2Z" /></>,
  cyclone: <><path d="M20 7.5c-2.1-2.2-6.5-2.6-9.3-.8-2.4 1.5-2.7 4.6-.7 5.8 1.7 1 4.1.2 4.3-1.6.1-1.3-1.5-2-2.4-1.1" /><path d="M4 16.5c2.1 2.2 6.5 2.6 9.3.8 2.4-1.5 2.7-4.6.7-5.8-1.7-1-4.1-.2-4.3 1.6-.1 1.3 1.5 2 2.4 1.1" /><path d="M18.5 3.8c1 .5 1.8 1.1 2.5 1.9M5.5 20.2c-1-.5-1.8-1.1-2.5-1.9" /></>,
  earthquake: <><path d="M4 20V9l4-3 4 3 4-4 4 3v12M4 20h16M8 12v2m8-2v2m-4-3-2 4h3l-1 3" /></>,
  other: <><circle cx="12" cy="12" r="8.5" /><path d="M12 11v5m0-8h.01" /></>,
  steps: <><path d="M4 19h16M6 15l4-4 3 2 5-6M15 7h3v3" /></>,
  review: <><path d="M12 3 20 6v5.8c0 5-3.4 8.6-8 10.7-4.6-2.1-8-5.7-8-10.7V6l8-3Z" /><path d="m9 12 2 2 4-4" /></>,
  response: <><path d="M4 7h10a4 4 0 1 1 0 8H9" /><path d="m12 11-4 4 4 4M5 4h5" /></>,
  location: <><path d="M19 10c0 5-7 11-7 11S5 15 5 10a7 7 0 1 1 14 0Z" /><circle cx="12" cy="10" r="2.2" /></>,
  clock: <><circle cx="12" cy="12" r="8.5" /><path d="M12 7v5l3 2" /></>,
  check: <><path d="m5 12 4 4L19 6" /></>,
};

function Icon({ name, size = 24, strokeWidth = 1.8, className = "" }) {
  return (
    <svg aria-hidden="true" className={className} width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={strokeWidth} strokeLinecap="round" strokeLinejoin="round">
      {iconShapes[name] ?? iconShapes.other}
    </svg>
  );
}

export default Icon;
