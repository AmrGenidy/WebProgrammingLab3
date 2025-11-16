function handleGraphClick(remoteCommandName) {
    const svg = document.getElementById('graph');
    if (!svg) return;

    const R = window.currentRValue;

    if (!R || R <= 0) {
        alert("Please select a valid Radius (R) before clicking the graph.");
        return;
    }

    const rect = svg.getBoundingClientRect();
    const x_pixel = event.clientX - rect.left;
    const y_pixel = event.clientY - rect.top;

    const finalX = ((x_pixel - 150) / 30.0).toFixed(2);
    const finalY = (-(y_pixel - 150) / 30.0).toFixed(2);

    window[remoteCommandName]([{ name: 'newX', value: finalX }, { name: 'newY', value: finalY }]);
}

function attachGraphListenersExternal(rValue) {
    const svg = document.getElementById('graph');
    if (svg) {
        window.currentRValue = rValue;

        svg.onclick = null;

        svg.onclick = (event) => {
            handleGraphClick('sendGraphCoords');
        };
    }
}