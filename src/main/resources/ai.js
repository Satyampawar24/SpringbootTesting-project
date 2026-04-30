<script>
function generateAI() {

    let scenario = document.querySelector('[name="testScenario"]').value;

    fetch('/ai/generate', {
        method: 'POST',
        headers: { 'Content-Type': 'text/plain' },
        body: scenario
    })
    .then(res => res.text())
    .then(data => {

        console.log(data);

        // ⚠️ Expect JSON from AI
        let json = JSON.parse(data);

        document.querySelector('[name="testSteps"]').value = json.testSteps;
        document.querySelector('[name="testData"]').value = json.testData;
        document.querySelector('[name="expectedResult"]').value = json.expectedResult;
        document.querySelector('[name="preconditions"]').value = json.preconditions;
    });
}
</script>