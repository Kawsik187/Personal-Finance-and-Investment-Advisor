import 'package:google_generative_ai/google_generative_ai.dart';
import '../models/advisor_request.dart';
import '../models/investment.dart'; // Ensure its attributes are considered

class AdvisorService {
  final String apiKey;
  late final GenerativeModel _model;

  AdvisorService({required this.apiKey}) {
    _model = GenerativeModel(
      model: 'gemini-pro',
      apiKey: apiKey,
    );
  }

  Future<String> getInvestmentAdvice(AdvisorRequest request) async {
    // Formatting the current investments using their properties
    final holdings = request.currentInvestments.map((i) {
      return '${i.type} (\$$i.amount, Risk: ${i.riskLevel}, Returns: ${i.expectedReturnRate}%)';
    }).join('; ');

    final goal = request.investmentGoal.name; // 'Growth', 'Income', or 'Balanced'
    final riskScore = request.riskScore;

    final prompt = '''
Based on these holdings [$holdings] and a risk score of $riskScore/10 with an investment goal of $goal, provide 3 bullet points of advice.
Ensure the response is strictly structured as bullet points, concise, and acts as an analysis of the user's current portfolio to reach their stated goal.
''';

    try {
      final content = [Content.text(prompt)];
      final response = await _model.generateContent(content);
      return response.text ?? 'No advice generated. Please try again.';
    } catch (e) {
      throw Exception('Failed to generate advice: $e');
    }
  }
}
