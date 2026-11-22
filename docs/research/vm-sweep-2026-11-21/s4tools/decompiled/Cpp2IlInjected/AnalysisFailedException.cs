using System;

namespace Cpp2IlInjected;

internal class AnalysisFailedException : Exception
{
	public extern AnalysisFailedException(string message);
}
