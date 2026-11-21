using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000626")]
[RequireComponent(typeof(Collider))]
public class FootballGoal : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FDB")]
	[SerializeField]
	public int GangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FDC")]
	[SerializeField]
	private UnityEvent AdditionalGoalEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001FDD")]
	private GoalResponse cachedResponse;

	[Cpp2IlInjected.Token(Token = "0x600258A")]
	[Cpp2IlInjected.Address(RVA = "0x5EACD0", Offset = "0x5E9CD0", VA = "0x1805EACD0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600258B")]
	[Cpp2IlInjected.Address(RVA = "0x385230", Offset = "0x384230", VA = "0x180385230")]
	public void SetupGoalResponse(GoalResponse response)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600258C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FootballGoal()
	{
	}
}
