package planner;

abstract class GPAEvaluation {
	 protected double calculatedGPA;  
	 protected String evaluationMessage;  
	
	 public GPAEvaluation(double calculatedGPA) {
	     this.calculatedGPA = calculatedGPA;
	 }
	
	 public abstract void evaluate(double targetGPA);
	
	 public String getEvaluationMessage() {
	     return evaluationMessage;
	 }
}