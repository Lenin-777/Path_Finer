// Global variables
let locations = [];
let map;
let currentMarkers = [];
let currentPolyline = null;
let graphData = null;
let currentRoute = null;
let currentView = 'map';

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    initializeMap();
    loadLocations();
    loadGraph();
    setupEventListeners();
});

/**
 * Initialize the Leaflet map
 */
function initializeMap() {
    // Center on Hyderabad
    const hyderabadCenter = [17.3850, 78.4867];

    map = L.map('map').setView(hyderabadCenter, 11);

    // Add OpenStreetMap tiles
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors',
        maxZoom: 19
    }).addTo(map);
}

/**
 * Load all available locations from the API
 */
function loadLocations() {
    fetch('/api/locations')
        .then(response => response.json())
        .then(data => {
            locations = data;
            populateSelectDropdowns();
            displayAllLocationsOnMap();
        })
        .catch(error => {
            console.error('Error loading locations:', error);
            showError('Failed to load locations');
        });
}

function loadGraph() {
    fetch('/api/graph')
        .then(response => response.json())
        .then(data => {
            graphData = data;
            renderGraphView();
        })
        .catch(error => {
            console.error('Error loading graph:', error);
        });
}

/**
 * Populate the location select dropdowns
 */
function populateSelectDropdowns() {
    const fromSelect = document.getElementById('from-location');
    const toSelect = document.getElementById('to-location');

    locations.forEach(loc => {
        const option1 = document.createElement('option');
        option1.value = loc.id;
        option1.textContent = loc.name;
        fromSelect.appendChild(option1);

        const option2 = document.createElement('option');
        option2.value = loc.id;
        option2.textContent = loc.name;
        toSelect.appendChild(option2);
    });
}

/**
 * Display all locations as small markers on the map
 */
function displayAllLocationsOnMap() {
    locations.forEach(loc => {
        const marker = L.circleMarker([loc.lat, loc.lon], {
            radius: 5,
            fillColor: '#999',
            color: '#666',
            weight: 1,
            opacity: 0.6,
            fillOpacity: 0.4
        })
        .bindPopup(`<strong>${loc.name}</strong>`)
        .addTo(map);
    });
}

/**
 * Setup event listeners
 */
function setupEventListeners() {
    document.getElementById('find-path-btn').addEventListener('click', findShortestPath);
    document.getElementById('reset-btn').addEventListener('click', reset);
    document.getElementById('map-view-btn').addEventListener('click', function() {
        switchVisualization('map');
    });
    document.getElementById('graph-view-btn').addEventListener('click', function() {
        switchVisualization('graph');
    });
}

/**
 * Find and display the shortest path
 */
function findShortestPath() {
    const fromId = document.getElementById('from-location').value;
    const toId = document.getElementById('to-location').value;

    // Validation
    if (!fromId || !toId) {
        showError('Please select both source and destination locations');
        return;
    }

    if (fromId === toId) {
        showError('Source and destination cannot be the same');
        return;
    }

    // Show loading indicator
    showLoading(true);
    hideError();

    // Call API
    fetch(`/api/shortest-path?from=${fromId}&to=${toId}`)
        .then(response => response.json())
        .then(data => {
            showLoading(false);
            if (data.error) {
                showError(data.error);
            } else if (data.found) {
                displayPath(data);
            } else {
                showError('No route found between selected locations');
            }
        })
        .catch(error => {
            showLoading(false);
            console.error('Error:', error);
            showError('Error finding path: ' + error.message);
        });
}

/**
 * Display the path on map and in results
 */
function displayPath(data) {
    // Clear previous markers and polyline
    clearMapMarkers();

    const path = data.path;
    const distance = data.distance;
    const waypoints = data.waypoints || [];
    const segments = data.segments || [];

    currentRoute = path.map(loc => loc.id);

    // Display route on map
    const pathCoordinates = path.map(loc => [loc.lat, loc.lon]);

    // Add route polyline
    if (currentPolyline) {
        map.removeLayer(currentPolyline);
    }
    currentPolyline = L.polyline(pathCoordinates, {
        color: '#667eea',
        weight: 4,
        opacity: 0.8,
        dashArray: '5, 5'
    }).addTo(map);

    // Add markers for each stop
    path.forEach((loc, index) => {
        let color, title;

        if (index === 0) {
            color = '#28a745';
            title = 'START: ' + loc.name;
        } else if (index === path.length - 1) {
            color = '#dc3545';
            title = 'END: ' + loc.name;
        } else {
            color = '#667eea';
            title = 'Stop ' + index + ': ' + loc.name;
        }

        const marker = L.circleMarker([loc.lat, loc.lon], {
            radius: 8,
            fillColor: color,
            color: '#fff',
            weight: 2,
            opacity: 1,
            fillOpacity: 0.9
        })
        .bindPopup(`<strong>${title}</strong>`)
        .addTo(map);

        currentMarkers.push(marker);
    });

    // Fit map to bounds
    const group = new L.featureGroup(currentMarkers);
    map.fitBounds(group.getBounds().pad(0.1));

    // Display results
    displayResults(path, distance, waypoints, segments);
    renderGraphView();
}

/**
 * Display results in the results section
 */
function displayResults(path, distance, waypoints, segments) {
    const resultsDiv = document.getElementById('results');
    document.getElementById('result-distance').textContent = distance.toFixed(2) + ' km';
    document.getElementById('result-stops').textContent = path.length + ' locations';

    // Display route steps
    const routeSteps = document.getElementById('route-steps');
    routeSteps.innerHTML = '';

    path.forEach((loc, index) => {
        const li = document.createElement('li');
        if (index === 0) {
            li.innerHTML = `<strong>START:</strong> ${loc.name}`;
        } else if (index === path.length - 1) {
            li.innerHTML = `<strong>END:</strong> ${loc.name}`;
        } else {
            li.innerHTML = `<strong>Stop ${index}:</strong> ${loc.name}`;
        }
        routeSteps.appendChild(li);
    });

    displayWaypointDetails(waypoints, segments);

    resultsDiv.style.display = 'block';
}

function switchVisualization(view) {
    currentView = view;

    const mapButton = document.getElementById('map-view-btn');
    const graphButton = document.getElementById('graph-view-btn');
    const mapView = document.getElementById('map');
    const graphView = document.getElementById('graph-view');

    if (view === 'map') {
        mapButton.classList.add('active');
        graphButton.classList.remove('active');
        mapView.style.display = 'block';
        graphView.style.display = 'none';
        setTimeout(function() {
            if (map) {
                map.invalidateSize();
            }
        }, 50);
    } else {
        mapButton.classList.remove('active');
        graphButton.classList.add('active');
        mapView.style.display = 'none';
        graphView.style.display = 'block';
        renderGraphView();
    }
}

function renderGraphView() {
    if (!graphData) {
        return;
    }

    const svg = document.getElementById('graph-svg');
    const width = 1000;
    const height = 700;
    const padding = 90;
    const nodes = graphData.nodes || [];
    const edges = graphData.edges || [];

    svg.innerHTML = '';

    const defs = document.createElementNS('http://www.w3.org/2000/svg', 'defs');
    defs.innerHTML = `
        <marker id="arrow" markerWidth="12" markerHeight="12" refX="10" refY="6" orient="auto" markerUnits="strokeWidth">
            <path d="M0,0 L12,6 L0,12 z" fill="#667eea"></path>
        </marker>
        <marker id="arrow-route" markerWidth="12" markerHeight="12" refX="10" refY="6" orient="auto" markerUnits="strokeWidth">
            <path d="M0,0 L12,6 L0,12 z" fill="#ff7f50"></path>
        </marker>
    `;
    svg.appendChild(defs);

    if (!nodes.length) {
        return;
    }

    const layout = buildGraphLayout(nodes, width, height, padding);
    const routeEdges = new Set();

    if (currentRoute && currentRoute.length > 1) {
        for (let i = 1; i < currentRoute.length; i++) {
            routeEdges.add(edgeKey(currentRoute[i - 1], currentRoute[i]));
        }
    }

    edges.forEach(edge => {
        const from = layout[edge.sourceId];
        const to = layout[edge.targetId];
        if (!from || !to) {
            return;
        }

        const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
        line.setAttribute('x1', from.x);
        line.setAttribute('y1', from.y);
        line.setAttribute('x2', to.x);
        line.setAttribute('y2', to.y);
        const highlighted = routeEdges.has(edgeKey(edge.sourceId, edge.targetId));
        line.setAttribute('class', highlighted ? 'graph-edge route-edge' : 'graph-edge');
        line.setAttribute('marker-end', highlighted ? 'url(#arrow-route)' : 'url(#arrow)');
        svg.appendChild(line);

        const labelX = (from.x + to.x) / 2;
        const labelY = (from.y + to.y) / 2;
        const text = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        text.setAttribute('x', labelX);
        text.setAttribute('y', labelY - 6);
        text.setAttribute('text-anchor', 'middle');
        text.setAttribute('class', 'graph-weight');
        text.textContent = edge.distance + ' km';
        svg.appendChild(text);
    });

    nodes.forEach(node => {
        const position = layout[node.id];
        if (!position) {
            return;
        }

        const group = document.createElementNS('http://www.w3.org/2000/svg', 'g');
        const nodeClass = getGraphNodeClass(node.id);
        group.setAttribute('class', `graph-node ${nodeClass}`.trim());
        group.setAttribute('transform', `translate(${position.x}, ${position.y})`);

        const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
        circle.setAttribute('r', '28');
        group.appendChild(circle);

        const label = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        label.setAttribute('y', '-2');
        label.textContent = node.name;
        group.appendChild(label);

        const idLabel = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        idLabel.setAttribute('y', '16');
        idLabel.setAttribute('font-size', '11');
        idLabel.setAttribute('fill', '#475569');
        idLabel.textContent = node.id;
        group.appendChild(idLabel);

        svg.appendChild(group);
    });
}

function buildGraphLayout(nodes, width, height, padding) {
    const layout = {};
    const minLat = Math.min(...nodes.map(node => node.lat));
    const maxLat = Math.max(...nodes.map(node => node.lat));
    const minLon = Math.min(...nodes.map(node => node.lon));
    const maxLon = Math.max(...nodes.map(node => node.lon));

    nodes.forEach(node => {
        const x = padding + ((node.lon - minLon) / Math.max(maxLon - minLon, 0.0001)) * (width - padding * 2);
        const y = height - padding - ((node.lat - minLat) / Math.max(maxLat - minLat, 0.0001)) * (height - padding * 2);
        layout[node.id] = { x, y };
    });

    return layout;
}

function edgeKey(first, second) {
    return first < second ? `${first}|${second}` : `${second}|${first}`;
}

function getGraphNodeClass(nodeId) {
    if (!currentRoute || !currentRoute.length) {
        return '';
    }

    if (nodeId === currentRoute[0]) {
        return 'route-start';
    }

    if (nodeId === currentRoute[currentRoute.length - 1]) {
        return 'route-end';
    }

    if (currentRoute.includes(nodeId)) {
        return 'route-waypoint';
    }

    return '';
}

/**
 * Display specific waypoint and segment details
 */
function displayWaypointDetails(waypoints, segments) {
    const detailsDiv = document.getElementById('waypoint-details');
    detailsDiv.innerHTML = '';

    waypoints.forEach((waypoint, index) => {
        const card = document.createElement('div');
        card.className = 'waypoint-card ' + waypoint.type;

        const segmentInfo = index === 0
            ? 'Starting point'
            : `${segments[index - 1].fromName} to ${segments[index - 1].toName}`;

        const legDistanceText = index === 0
            ? '0.00 km'
            : `${waypoint.legDistance.toFixed(2)} km`;

        card.innerHTML = `
            <div class="title">${waypoint.index}. ${waypoint.name}</div>
            <div class="meta">
                <span><strong>Type:</strong> ${waypoint.type}</span>
                <span><strong>From:</strong> ${waypoint.from || 'N/A'}</span>
                <span><strong>Leg:</strong> ${legDistanceText}</span>
                <span><strong>Total:</strong> ${waypoint.cumulativeDistance.toFixed(2)} km</span>
                <span><strong>Segment:</strong> ${segmentInfo}</span>
            </div>
        `;

        detailsDiv.appendChild(card);
    });
}

/**
 * Clear all map markers
 */
function clearMapMarkers() {
    currentMarkers.forEach(marker => {
        map.removeLayer(marker);
    });
    currentMarkers = [];

    if (currentPolyline) {
        map.removeLayer(currentPolyline);
        currentPolyline = null;
    }
}

/**
 * Reset the application
 */
function reset() {
    document.getElementById('from-location').value = '';
    document.getElementById('to-location').value = '';
    document.getElementById('results').style.display = 'none';
    hideError();
    showLoading(false);
    clearMapMarkers();
    currentRoute = null;
    renderGraphView();
}

/**
 * Show error message
 */
function showError(message) {
    const errorDiv = document.getElementById('error-message');
    errorDiv.textContent = '⚠️ ' + message;
    errorDiv.style.display = 'block';
}

/**
 * Hide error message
 */
function hideError() {
    document.getElementById('error-message').style.display = 'none';
}

/**
 * Show/hide loading indicator
 */
function showLoading(show) {
    const loadingDiv = document.getElementById('loading');
    loadingDiv.style.display = show ? 'block' : 'none';
    document.getElementById('find-path-btn').disabled = show;
}
