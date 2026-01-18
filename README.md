# Hytale Kuma

> [!CAUTION]
> I used AI for this project as I have no prior experience with java and just needed it to solve an issue I had.

A simple plugin to send a get request to an endpoint on a schedule. Useful for uptime monotoring with services like uptime kuma using the `push` monitor type. (sending a ping back to the uptime service instead of the other way around)

## Installation
Go to the [releases](https://github.com/corey-truscott/HytaleKuma/releases/) page and download the jar file, or compile from source using ./gradlew build.

Upon server startup with the mod installed, you can run `/hytalekuma` to verify its installed, or look in the server logs to see the get requests being recieved.

## Configuration
In your server files, go to mods/HytaleKuma_HytaleKuma and open the `config` file (no file extension) and modify your settings. (these will live refresh, no need to restart the server)

| Option          | Description                                                                 |
|-----------------|-----------------------------------------------------------------------------|
| endpoint         | URL to send GET requests to                                                |
| interval         | How often to send requests (in seconds)                                    |
| silentSuccession | Suppresses output of successful requests to reduce console spam (can still respond with anything, even 404) |


> [!NOTE]
> This repo used [Kaupenjoe's Hytale-Example-Plugin](https://github.com/Kaupenjoe/Hytale-Example-Plugin) as a base
