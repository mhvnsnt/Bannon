using System;
using Cpp2IlInjected;

namespace SuperGenius.Scripts.Health;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002E7")]
public class Health
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001018")]
	public bool NotifyOnDepleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001019")]
	public Action DepletedAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400101A")]
	private float _current;

	[Cpp2IlInjected.Token(Token = "0x17000141")]
	public float Current
	{
		[Cpp2IlInjected.Token(Token = "0x6000F19")]
		[Cpp2IlInjected.Address(RVA = "0x404520", Offset = "0x403520", VA = "0x180404520")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000F1A")]
	[Cpp2IlInjected.Address(RVA = "0x404530", Offset = "0x403530", VA = "0x180404530")]
	public Health()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F1B")]
	[Cpp2IlInjected.Address(RVA = "0x404540", Offset = "0x403540", VA = "0x180404540")]
	public Health(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F1C")]
	[Cpp2IlInjected.Address(RVA = "0x404550", Offset = "0x403550", VA = "0x180404550")]
	public bool Modify(float amount)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F1D")]
	[Cpp2IlInjected.Address(RVA = "0x404590", Offset = "0x403590", VA = "0x180404590")]
	public bool IsDepleted()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F1E")]
	[Cpp2IlInjected.Address(RVA = "0x4045A0", Offset = "0x4035A0", VA = "0x1804045A0")]
	public void NotifyHealthDepleted()
	{
	}
}
