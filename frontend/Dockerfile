# =============================================================
#  Image Docker du FRONTEND (Angular servi par Nginx)
#  Étape 1 : build Angular dans une image Node
#  Étape 2 : copie du résultat dans une petite image Nginx
# =============================================================

# ---------- Étape 1 : build ----------
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npx ng build --configuration production

# ---------- Étape 2 : exécution ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
