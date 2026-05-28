/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        background: "#050B14",
        panel: "rgba(10, 25, 47, 0.75)",
        primary: "#00F0FF",
        secondary: "#8A2BE2",
        danger: "#FF2A2A",
        warning: "#FFD700",
        success: "#00FF7F"
      },
      backgroundImage: {
        'glass-gradient': 'linear-gradient(135deg, rgba(255, 255, 255, 0.05) 0%, rgba(255, 255, 255, 0.01) 100%)',
      }
    },
  },
  plugins: [],
}