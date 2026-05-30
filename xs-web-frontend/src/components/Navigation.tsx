import { useState, useEffect } from 'react';

const NAV_ITEMS = [
  { label: '首页', href: '/' },
  { label: '产品中心', href: '/products' },
  { label: '关于我们', href: '/about' },
  { label: '新闻案例', href: '/news' },
  { label: '在线询价', href: '/inquiry' },
];

export default function Navigation() {
  const [menuOpen, setMenuOpen] = useState(false);
  const [current, setCurrent] = useState('/');

  useEffect(() => {
    setCurrent(window.location.pathname);
  }, []);

  return (
    <nav className="bg-white/90 backdrop-blur-md sticky top-0 z-50 border-b border-gray-100/60 shadow-nav">
      <div className="max-w-[1800px] mx-auto px-6 lg:px-12">
        <div className="flex items-center justify-between h-[72px]">
          <a href="/" className="flex items-center gap-3">
            <span className="w-[42px] h-[42px] rounded-xl bg-primary flex items-center justify-center text-white font-extrabold text-lg">新</span>
            <span className="text-xl font-extrabold text-surface-dark tracking-tight">新鼎电炉</span>
          </a>

          <div className="hidden md:flex items-center gap-1">
            {NAV_ITEMS.map(item => {
              const isActive = current === item.href || (item.href !== '/' && current.startsWith(item.href));
              return (
                <a
                  key={item.href}
                  href={item.href}
                  className={`relative px-4 py-2.5 text-base font-medium rounded-xl transition-all duration-200 focus-visible:outline-2 focus-visible:outline-primary focus-visible:outline-offset-2 ${
                    isActive
                      ? 'text-primary bg-primary/5'
                      : 'text-gray-600 hover:text-primary hover:bg-gray-50'
                  }`}
                >
                  {item.label}
                  {isActive && (
                    <span className="absolute bottom-1 left-1/2 -translate-x-1/2 w-6 h-[3px] bg-primary rounded-full" />
                  )}
                </a>
              );
            })}
          </div>

          <button
            className="md:hidden p-3 rounded-xl hover:bg-gray-50 transition-colors focus-visible:outline-2 focus-visible:outline-primary"
            onClick={() => setMenuOpen(!menuOpen)}
            aria-label="菜单"
          >
            <svg className="w-6 h-6" fill="none" stroke="currentColor" strokeWidth={1.5} viewBox="0 0 24 24">
              {menuOpen
                ? <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
                : <path strokeLinecap="round" strokeLinejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5" />
              }
            </svg>
          </button>
        </div>

        {menuOpen && (
          <div className="md:hidden border-t border-gray-50 py-2 pb-4">
            {NAV_ITEMS.map(item => (
              <a
                key={item.href}
                href={item.href}
                className={`block px-4 py-3 rounded-lg text-base font-medium transition-colors ${
                  current === item.href ? 'text-primary bg-primary/5' : 'text-gray-600 hover:bg-gray-50'
                }`}
                onClick={() => setMenuOpen(false)}
              >
                {item.label}
              </a>
            ))}
          </div>
        )}
      </div>
    </nav>
  );
}
