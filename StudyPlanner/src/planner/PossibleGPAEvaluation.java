package planner;

class PossibleGPAEvaluation extends GPAEvaluation {
    public PossibleGPAEvaluation(double calculatedGPA) {
        super(calculatedGPA);
    }

    @Override
    public void evaluate(double targetGPA) {
        if (calculatedGPA >= targetGPA) {
            evaluationMessage = "POSSIBLE";
        } else {
            evaluationMessage = "IMPOSSIBLE";
        }
    }
}