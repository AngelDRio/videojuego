@echo off

start cmd /k java -cp target/classes es.etg.dam.psp.servidor.Servidor

timeout /t 2 >nul

start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Juan
start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Ana

start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Juan
start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Ana

start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Juan
start cmd /k java -cp target/classes es.etg.dam.psp.cliente.Cliente Ana

pause