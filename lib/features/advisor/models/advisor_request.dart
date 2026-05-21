import 'investment.dart';

enum InvestmentGoal { Growth, Income, Balanced }

class AdvisorRequest {
  final int riskScore; // 1-10
  final InvestmentGoal investmentGoal;
  final List<Investment> currentInvestments;

  AdvisorRequest({
    required this.riskScore,
    required this.investmentGoal,
    required this.currentInvestments,
  }) : assert(riskScore >= 1 && riskScore <= 10, 'Risk score must be between 1 and 10');
}
