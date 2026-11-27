/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#f3f1ff',
          100: '#e9e6ff',
          200: '#d7d2ff',
          300: '#b9b0fb',
          400: '#9788f5',
          500: '#7568e8',
          600: '#6254d1',
          700: '#5144ad',
          800: '#40378a',
          900: '#302966'
        },
        skysoft: '#8db7f5',
        ink: '#25263a',
        muted: '#6f7487',
        canvas: '#f7f8fc',
        line: '#e9ebf3',
        success: '#61b796',
        warning: '#e9a65b',
        danger: '#df7e88'
      },
      fontFamily: {
        sans: [
          '"Segoe UI Variable Text"',
          '"Segoe UI"',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Microsoft YaHei"',
          'sans-serif'
        ]
      },
      borderRadius: {
        '2xl': '1.25rem',
        '3xl': '1.75rem',
        '4xl': '2.25rem'
      },
      boxShadow: {
        soft: '0 18px 50px -24px rgba(60, 63, 110, 0.22)',
        card: '0 12px 36px -22px rgba(50, 53, 92, 0.22)',
        float: '0 24px 70px -28px rgba(74, 70, 160, 0.32)'
      },
      keyframes: {
        float: {
          '0%, 100%': { transform: 'translateY(0)' },
          '50%': { transform: 'translateY(-10px)' }
        },
        'fade-up': {
          from: { opacity: '0', transform: 'translateY(18px)' },
          to: { opacity: '1', transform: 'translateY(0)' }
        },
        shimmer: {
          '0%': { backgroundPosition: '-600px 0' },
          '100%': { backgroundPosition: '600px 0' }
        }
      },
      animation: {
        float: 'float 6s ease-in-out infinite',
        'fade-up': 'fade-up .55s cubic-bezier(.22,.8,.35,1) both',
        shimmer: 'shimmer 1.8s linear infinite'
      }
    }
  },
  plugins: []
}
