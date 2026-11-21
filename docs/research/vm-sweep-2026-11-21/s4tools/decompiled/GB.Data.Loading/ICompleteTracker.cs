using Cpp2IlInjected;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B3")]
public interface ICompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x17000409")]
	bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002844")]
		[Cpp2IlInjected.Address(Slot = "1")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x1700040A")]
	AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002845")]
		[Cpp2IlInjected.Address(Slot = "2")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x6002843")]
	[Cpp2IlInjected.Address(Slot = "0")]
	float PercentComplete();
}
