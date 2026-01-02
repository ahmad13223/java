const express = require('express');
const http = require('http');
const { Server } = require('socket.io');
const { spawn } = require('child_process');
const path = require('path');

const app = express();
const server = http.createServer(app);
const io = new Server(server);

// Serve static files from 'public' directory
app.use(express.static(path.join(__dirname, 'public')));

io.on('connection', (socket) => {
    console.log('A user connected');

    // Spawn the Java process
    // Assumes the compiled Java classes are in ../out
    // running command: java -cp ../out guessinggame.GuessingGame
    // We use 'cwd' (current working directory) as the parent folder so it can find players.txt
    const javaProcess = spawn('java', ['-cp', 'out', 'guessinggame.GuessingGame'], {
        cwd: path.join(__dirname, '..')
    });

    // Handle Java Output (STDOUT)
    javaProcess.stdout.on('data', (data) => {
        const text = data.toString();
        socket.emit('java-output', text);
    });

    // Handle Java Errors (STDERR)
    javaProcess.stderr.on('data', (data) => {
        const text = data.toString();
        console.error(`Java Error: ${text}`);
        socket.emit('java-error', text);
    });

    // Handle Process Exit
    javaProcess.on('close', (code) => {
        console.log(`Java process exited with code ${code}`);
        socket.emit('java-exit', code);
    });

    // Handle Input from Web Client
    socket.on('user-input', (input) => {
        if (javaProcess.stdin.writable) {
            javaProcess.stdin.write(input + '\n');
        }
    });

    socket.on('disconnect', () => {
        console.log('User disconnected');
        // Kill the Java process when user leaves to prevent zombies
        javaProcess.kill();
    });
});

const PORT = 3333;
server.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`);
    console.log("AI GUESSING GAME IS LIVE!");
});
