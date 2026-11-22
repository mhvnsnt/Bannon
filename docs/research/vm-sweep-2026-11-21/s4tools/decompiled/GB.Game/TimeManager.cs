using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x20005F9")]
public class TimeManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001EF0")]
	private float _gameplayTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001EF1")]
	private float _pauseTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001EF2")]
	private float _changeSpeed;

	[Cpp2IlInjected.Token(Token = "0x17000382")]
	public float GamePlayTime
	{
		[Cpp2IlInjected.Token(Token = "0x60023E9")]
		[Cpp2IlInjected.Address(RVA = "0x387CD0", Offset = "0x386CD0", VA = "0x180387CD0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60023EA")]
		[Cpp2IlInjected.Address(RVA = "0x5CD570", Offset = "0x5CC570", VA = "0x1805CD570")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000383")]
	public float PauseTime
	{
		[Cpp2IlInjected.Token(Token = "0x60023EB")]
		[Cpp2IlInjected.Address(RVA = "0x5CD5A0", Offset = "0x5CC5A0", VA = "0x1805CD5A0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60023EC")]
		[Cpp2IlInjected.Address(RVA = "0x5CD5B0", Offset = "0x5CC5B0", VA = "0x1805CD5B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60023ED")]
	[Cpp2IlInjected.Address(RVA = "0x5CD5E0", Offset = "0x5CC5E0", VA = "0x1805CD5E0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023EE")]
	[Cpp2IlInjected.Address(RVA = "0x5CD8F0", Offset = "0x5CC8F0", VA = "0x1805CD8F0")]
	public TimeManager()
	{
	}
}
