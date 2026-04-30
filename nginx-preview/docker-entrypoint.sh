#!/bin/sh
set -e
envsubst '${KK_ADDR} ${TICKET_API_HOST} ${FILE_DOMAIN}' \
    < /etc/nginx/templates/default.conf.template \
    > /etc/nginx/conf.d/default.conf
exec "$@"
