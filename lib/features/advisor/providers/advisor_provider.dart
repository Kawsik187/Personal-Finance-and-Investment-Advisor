import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/advisor_request.dart';
import '../services/advisor_service.dart';

// Provides the AdvisorService instance
final advisorServiceProvider = Provider((ref) {
  // TODO: Securely provide your API Key here (e.g. from env)
  return AdvisorService(apiKey: 'YOUR_GEMINI_API_KEY'); 
});

// Provides the State using FutureProvider so UI can handle loading/error/success easily
final advisorProvider = FutureProvider.autoDispose.family<String, AdvisorRequest>((ref, request) async {
  final service = ref.watch(advisorServiceProvider);
  return await service.getInvestmentAdvice(request);
});
