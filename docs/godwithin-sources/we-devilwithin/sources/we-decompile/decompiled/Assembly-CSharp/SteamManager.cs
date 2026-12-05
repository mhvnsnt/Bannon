using System;
using System.Text;
using AOT;
using Steamworks;
using UnityEngine;

[DisallowMultipleComponent]
public class SteamManager : MonoBehaviour
{
	protected static bool GIPGBMFFCAH;

	protected static SteamManager GBCJHBGILNG;

	protected bool BDLCMMIJKEF;

	protected SteamAPIWarningMessageHook_t FCKENIIKHNN;

	protected static SteamManager DAACMOGJJHN
	{
		get
		{
			//IL_0012: Unknown result type (might be due to invalid IL or missing references)
			if ((Object)(object)GBCJHBGILNG == (Object)null)
			{
				return new GameObject("SteamManager").AddComponent<SteamManager>();
			}
			return GBCJHBGILNG;
		}
	}

	public static bool LHAIOCMDOLP => DAACMOGJJHN.BDLCMMIJKEF;

	protected virtual void OnEnable()
	{
		//IL_002c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0036: Expected O, but got Unknown
		if ((Object)(object)GBCJHBGILNG == (Object)null)
		{
			GBCJHBGILNG = this;
		}
		if (BDLCMMIJKEF && FCKENIIKHNN == null)
		{
			FCKENIIKHNN = new SteamAPIWarningMessageHook_t(KLIAHBMLPIL);
			SteamClient.SetWarningMessageHook(FCKENIIKHNN);
		}
	}

	protected virtual void OnDestroy()
	{
		if (!((Object)(object)GBCJHBGILNG != (Object)(object)this))
		{
			GBCJHBGILNG = null;
			if (BDLCMMIJKEF)
			{
				SteamAPI.Shutdown();
			}
		}
	}

	protected virtual void Update()
	{
		if (BDLCMMIJKEF)
		{
			SteamAPI.RunCallbacks();
		}
	}

	[MonoPInvokeCallback(typeof(SteamAPIWarningMessageHook_t))]
	protected static void KLIAHBMLPIL(int OLBLCFAPOBG, StringBuilder PBGDHMALLFB)
	{
		Debug.LogWarning((object)PBGDHMALLFB);
	}

	[RuntimeInitializeOnLoadMethod(/*Could not decode attribute arguments.*/)]
	private static void InitOnPlayMode()
	{
		GIPGBMFFCAH = false;
		GBCJHBGILNG = null;
	}

	protected virtual void Awake()
	{
		//IL_0061: Unknown result type (might be due to invalid IL or missing references)
		if ((Object)(object)GBCJHBGILNG != (Object)null)
		{
			Object.Destroy((Object)(object)((Component)this).gameObject);
			return;
		}
		GBCJHBGILNG = this;
		if (GIPGBMFFCAH)
		{
			throw new Exception("Tried to Initialize the SteamAPI twice in one session!");
		}
		Object.DontDestroyOnLoad((Object)(object)((Component)this).gameObject);
		if (!Packsize.Test())
		{
			Debug.LogError((object)"[Steamworks.NET] Packsize Test returned false, the wrong version of Steamworks.NET is being run in this platform.", (Object)(object)this);
		}
		if (!DllCheck.Test())
		{
			Debug.LogError((object)"[Steamworks.NET] DllCheck Test returned false, One or more of the Steamworks binaries seems to be the wrong version.", (Object)(object)this);
		}
		try
		{
			if (SteamAPI.RestartAppIfNecessary(AppId_t.Invalid))
			{
				Debug.Log((object)"[Steamworks.NET] Shutting down because RestartAppIfNecessary returned true. Steam will restart the application.");
				Application.Quit();
				return;
			}
		}
		catch (DllNotFoundException ex)
		{
			Debug.LogError((object)("[Steamworks.NET] Could not load [lib]steam_api.dll/so/dylib. It's likely not in the correct location. Refer to the README for more details.\n" + ex), (Object)(object)this);
			Application.Quit();
			return;
		}
		BDLCMMIJKEF = SteamAPI.Init();
		if (!BDLCMMIJKEF)
		{
			Debug.LogError((object)"[Steamworks.NET] SteamAPI_Init() failed. Refer to Valve's documentation or the comment above this line for more information.", (Object)(object)this);
		}
		else
		{
			GIPGBMFFCAH = true;
		}
	}
}
