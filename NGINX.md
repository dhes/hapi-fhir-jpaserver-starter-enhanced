This is the nginx configuration that seems to work well as a reverse proxy for a server at enhanced.hopena.info with an SSL certificate which routes 80 to 8080 so that `https://enhanced.hopen.info/fhir` works as the endpoint. 

```
  # HTTPS server block (443)
  server {
      server_name enhanced.hopena.info;

      listen 443 ssl; # managed by Certbot
      ssl_certificate /etc/letsencrypt/live/enhanced.hopena.info/fullchain.pem; # managed by Certbot
      ssl_certificate_key /etc/letsencrypt/live/enhanced.hopena.info/privkey.pem; # managed by Certbot
      include /etc/letsencrypt/options-ssl-nginx.conf; # managed by Certbot
      ssl_dhparam /etc/letsencrypt/ssl-dhparams.pem; # managed by Certbot

      location / {
          # Handle preflight requests FIRST (before proxy_pass)
          if ($request_method = OPTIONS) {
              add_header Access-Control-Allow-Origin https://cql-runner.dataphoria.org always;
              add_header Access-Control-Allow-Methods "GET, POST, PUT, DELETE, OPTIONS" always;
              add_header Access-Control-Allow-Headers "DNT,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Range,Authorization" always;
              add_header Access-Control-Max-Age 1728000 always;
              add_header Content-Type 'text/plain; charset=utf-8' always;
              add_header Content-Length 0 always;
              return 204;
          }

          proxy_pass http://localhost:8080;

          # Max body size for FHIR POSTs
          client_max_body_size 15M;

          # Forward headers
          proxy_set_header Host $host;
          proxy_set_header X-Real-IP $remote_addr;
          proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
          proxy_set_header X-Forwarded-Proto $scheme;

          # CORS headers for actual requests
          # add_header Access-Control-Allow-Origin https://cql-runner.dataphoria.org always;
          # add_header Access-Control-Allow-Methods "GET, POST, PUT, DELETE, OPTIONS" always;
          # add_header Access-Control-Allow-Headers "DNT,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Range,Authorization" always;
      }
  }

  # HTTP redirect block (unchanged)
  server {
      if ($host = enhanced.hopena.info) {
          return 301 https://$host$request_uri;
      } # managed by Certbot

      listen 80;
      server_name enhanced.hopena.info;
      return 404; # managed by Certbot
  }
```