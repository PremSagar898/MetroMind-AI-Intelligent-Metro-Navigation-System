/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        primary:  { DEFAULT: "#6366f1", dark: "#4f46e5" },
        metro:    { red: "#E53935", blue: "#1E88E5", green: "#43A047" }
      }
    }
  },
  plugins: []
}
