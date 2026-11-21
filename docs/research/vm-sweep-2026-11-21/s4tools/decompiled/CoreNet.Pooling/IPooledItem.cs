using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000391")]
public interface IPooledItem
{
	[Cpp2IlInjected.Token(Token = "0x1700018B")]
	bool Pooled
	{
		[Cpp2IlInjected.Token(Token = "0x6001301")]
		[Cpp2IlInjected.Address(Slot = "0")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x1400002F")]
	event RepoolHandler OnRepool;

	[Cpp2IlInjected.Token(Token = "0x6001304")]
	[Cpp2IlInjected.Address(Slot = "3")]
	GameObject GetGameObject();

	[Cpp2IlInjected.Token(Token = "0x6001305")]
	[Cpp2IlInjected.Address(Slot = "4")]
	void OnSpawn();

	[Cpp2IlInjected.Token(Token = "0x6001306")]
	[Cpp2IlInjected.Address(Slot = "5")]
	void Repool();

	[Cpp2IlInjected.Token(Token = "0x6001307")]
	[Cpp2IlInjected.Address(Slot = "6")]
	void SetNamePrefix(string prefix);

	[Cpp2IlInjected.Token(Token = "0x6001308")]
	[Cpp2IlInjected.Address(Slot = "7")]
	void PostSpawn();
}
