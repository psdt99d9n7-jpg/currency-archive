#!/usr/bin/env bash
U=http://localhost:8080
J='Content-Type: application/json'

run() { echo "\$ $1"; eval "$1"; echo; echo; }

run "curl -s $U/health"
run "curl -s -i -X POST $U/currencies -H '$J' -d '{\"code\":\"USD\",\"name\":\"Доллар США\"}'"
run "curl -s -i -X POST $U/currencies -H '$J' -d '{\"code\":\"EUR\",\"name\":\"Евро\"}'"
run "curl -s $U/currencies"
run "curl -s -i -X POST $U/rates -H '$J' -d '{\"currency\":\"USD\",\"rate\":92.5,\"rateDate\":\"2026-01-15\"}'"
run "curl -s -X POST $U/rates -H '$J' -d '{\"currency\":\"USD\",\"rate\":93.1,\"rateDate\":\"2026-01-16\"}'"
run "curl -s -X POST $U/rates -H '$J' -d '{\"currency\":\"USD\",\"rate\":91.8,\"rateDate\":\"2026-01-17\"}'"
run "curl -s -X POST $U/rates -H '$J' -d '{\"currency\":\"EUR\",\"rate\":100.2,\"rateDate\":\"2026-01-17\"}'"
run "curl -s '$U/rates?currency=USD'"
run "curl -s -i $U/analytics/summary/USD"
run "curl -s -i $U/analytics/summary/USD"
run "curl -s '$U/analytics/convert?from=USD&to=EUR&amount=100'"
run "curl -s '$U/analytics/convert?from=EUR&to=RUB&amount=10'"
run "curl -s -i -X POST $U/rates -H '$J' -d '{\"currency\":\"GBP\",\"rate\":115,\"rateDate\":\"2026-01-17\"}'"
run "curl -s -i -X POST $U/rates -H '$J' -d '{\"currency\":\"USD\",\"rate\":90,\"rateDate\":\"2026-01-17\"}'"
run "curl -s -i $U/analytics/summary/CNY"
