/** @type {import('tailwindcss').Config} */
export default {
  content: ['./src/**/*.{astro,html,js,jsx,md,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: { DEFAULT: '#E8532E', light: '#F0734D', dark: '#C43D1E' },
        accent: { DEFAULT: '#C8884A', light: '#D4A06A', dark: '#A06830' },
        surface: {
          DEFAULT: '#FFFFFF',
          muted: '#F8F6F4',
          dark: '#1A1410',
        },
      },
      fontFamily: {
        sans: ['"Noto Sans SC"', 'sans-serif'],
      },
      fontSize: {
        'display': ['3.5rem', { lineHeight: '1.1', fontWeight: '700' }],
        'heading': ['2rem', { lineHeight: '1.25', fontWeight: '600' }],
        'subhead': ['1.125rem', { lineHeight: '1.4', fontWeight: '500' }],
      },
      boxShadow: {
        'card': '0 1px 3px rgba(0,0,0,0.06), 0 1px 2px rgba(0,0,0,0.04)',
        'card-hover': '0 8px 30px rgba(0,0,0,0.08), 0 2px 8px rgba(0,0,0,0.04)',
        'button': '0 2px 8px rgba(232,83,46,0.25)',
        'nav': '0 1px 3px rgba(0,0,0,0.04)',
      },
      borderRadius: {
        'card': '1rem',
        'button': '0.75rem',
      },
    },
  },
  plugins: [],
};
