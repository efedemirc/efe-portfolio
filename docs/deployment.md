# Deployment

`compose.prod.yml` runs the whole site on one Linux server with Docker. It does not depend on a
provider. 4 GB of memory are comfortable, because the images are built on the server.

```
browser ──HTTPS──> Caddy ──> nginx (React build) ──/api──> Spring Boot ──> PostgreSQL
```

- Caddy gets the certificate from Let's Encrypt and renews it. Only its ports 80 and 443 are open.
- The database is in a network of its own that only the backend can reach.
- There are no default passwords. Without its settings the site does not start.
- Caddy asks search engines not to list the site (`X-Robots-Tag: noindex`). Who has the link can still open it.
- Caddy and nginx do not log requests, so no visitor addresses are stored.

## Before the first start

1. A server with a current Linux and [Docker Engine](https://docs.docker.com/engine/install/).
   Log in with an SSH key and turn off the login with a password.
2. A domain with an `A` record that points to the IPv4 address of the server. Add an `AAAA` record only
   if the server can be reached over IPv6. The certificate only works once the domain points to the server.
3. Ports 80 (TCP) and 443 (TCP and UDP) open in the firewall of the provider, plus 22 for SSH.
   Docker opens its ports past `ufw`, so the firewall of the provider is the one that counts.

## First start

On the server:

```bash
git clone https://github.com/efedemirc/efe-portfolio.git
cd efe-portfolio
cp .env.example .env
chmod 600 .env
openssl rand -hex 24      # prints a random password
nano .env                 # remove the # in front of DB_PASSWORD and SITE_DOMAIN, fill in both
docker compose -f compose.prod.yml up -d --build --wait
```

`SITE_DOMAIN` is only the name, for example `example.com`, without `https://`. A password from the
command above works as it is, characters like `$` or `#` have a meaning in `.env`. The database keeps the
password of the first start. Changing it in `.env` later is not enough, it must also be changed in the
database.

Then check the certificate, it can take a minute the first time:

```bash
curl -I https://example.com      # must answer with 200 and without a certificate error
```

If it does not work: `docker compose -f compose.prod.yml logs caddy --tail 100`

## Update

```bash
git pull
docker compose -f compose.prod.yml pull --ignore-buildable
docker compose -f compose.prod.yml build --pull
docker compose -f compose.prod.yml up -d --force-recreate --wait
```

The second and third line also fetch security updates for PostgreSQL, Caddy, nginx and Java, so run
this from time to time even without changes of your own. The site is away for a few seconds while the containers are replaced. After a reboot of the server it
starts by itself.

### Every month by itself

`scripts/update.sh` does the steps above and also makes a backup first, updates the system packages, removes
old images and restarts the server if an update needs it. To run it on the first day of every month at 4
(time of the server), once as root:

```bash
cat > /etc/cron.d/portfolio-update <<'EOF'
0 4 1 * * root cd /root/efe-portfolio && mkdir -p backups && ./scripts/update.sh >> backups/update.log 2>&1
EOF
```

It puts online whatever is in `main`. If the build fails, the old version keeps running. Nobody is notified,
so look into `backups/update.log` from time to time.

## Backup

```bash
./scripts/backup.sh       # writes backups/portfolio-<time>.sql.gz
```

Every night at 3, with `crontab -e` as a user who may run Docker (adjust the folder, and create it
once with `mkdir -p backups`):

```
0 3 * * * cd /home/me/efe-portfolio && ./scripts/backup.sh >> backups/backup.log 2>&1
```

Old backups are not deleted by themselves, they are only a few kilobytes each. A backup on the same server does not help when the server is lost. To copy them to a Windows machine:

```powershell
scp -r me@example.com:efe-portfolio/backups .
```

All content also lives in the Flyway migrations. Even without a backup, a new server shows the same site.

## Restore

```bash
./scripts/restore.sh backups/portfolio-20270101T030000Z.sql.gz
```

The script refuses damaged files, saves the current state first and then replaces everything at once.
If something fails, the database stays as it was.

## Test it without a server

`scripts/smoke-test.sh` starts the setup for `portfolio.localhost` with a throwaway database, checks it
and removes it again. CI does the same for every pull request. It needs free ports 80 and 443; on
Windows, run it in Git Bash.
