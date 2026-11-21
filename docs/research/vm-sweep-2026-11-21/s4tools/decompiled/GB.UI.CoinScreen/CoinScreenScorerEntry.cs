using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.CoinScreen;

[Cpp2IlInjected.Token(Token = "0x2000713")]
public class CoinScreenScorerEntry : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002401")]
	[SerializeField]
	private RectTransform BeastFieldParentRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002402")]
	[SerializeField]
	private RectTransform ScoreFieldParentRef;

	[Cpp2IlInjected.Token(Token = "0x4002403")]
	private const string BEAST_BALLOON_RESOURCE_PATH = "CoinScreen/UIDummies/UIBeastFaceDummy";

	[Cpp2IlInjected.Token(Token = "0x4002404")]
	private const string STAR_FILLED_BALLOON_RESOURCE_PATH = "CoinScreen/UIDummies/UIFilledStarDummy";

	[Cpp2IlInjected.Token(Token = "0x4002405")]
	private const string STAR_EMPTY_BALLOON_RESOURCE_PATH = "CoinScreen/UIDummies/UIEmptyStarDummy";

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002406")]
	private int previousScore;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002407")]
	private CoinScreenBalloon _cachedBeastFace;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002408")]
	private GameObject[] spawnedEmptyBalloons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002409")]
	private CoinScreenBalloon[] spawnedFilledBalloons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400240A")]
	public Color _cachedBeastColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400240B")]
	private bool _isDestroying;

	[Cpp2IlInjected.Token(Token = "0x6002B16")]
	[Cpp2IlInjected.Address(RVA = "0x64C260", Offset = "0x64B260", VA = "0x18064C260")]
	public void SetupBeastSection(Color beastColor, int numEntries)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B17")]
	[Cpp2IlInjected.Address(RVA = "0x64C520", Offset = "0x64B520", VA = "0x18064C520")]
	public void SetupScoreSection(int startScore, int maxScore, int numEntries, AudioClip inflate, AudioClip pop)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B18")]
	[Cpp2IlInjected.Address(RVA = "0x64CED0", Offset = "0x64BED0", VA = "0x18064CED0")]
	public void ResizeEntry(int numEntries)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B19")]
	[Cpp2IlInjected.Address(RVA = "0x64D070", Offset = "0x64C070", VA = "0x18064D070")]
	public void UpdateScoreSection(int newScore)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B1A")]
	[Cpp2IlInjected.Address(RVA = "0x64D300", Offset = "0x64C300", VA = "0x18064D300")]
	public void Destroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B1B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CoinScreenScorerEntry()
	{
	}
}
