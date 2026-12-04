using UnityEngine;
using UnityEngine.UI;

public class Scene_Charts : MonoBehaviour
{
	public GameObject[] gRank = new GameObject[11];

	public GameObject gTitle;

	public Text textTitle;

	public int revealTim = 270;

	public int[] react = new int[9];

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(25);
		Characters.CPKGFHMGIKA();
		react = new int[9];
		for (int i = 1; i <= 8; i++)
		{
			Roster roster = Characters.fedData[LIPNHOMGGHF.JJKLBHGFJNF[i]];
			gRank[i] = GameObject.Find("Rank" + i.ToString("00"));
			gRank[i].transform.Find("Rank").gameObject.GetComponent<Text>().text = i + ".";
			GameObject gameObject = gRank[i].transform.Find("Name").gameObject;
			gameObject.GetComponent<Text>().text = roster.name;
			if (roster.id == Progress.fed)
			{
				gameObject.GetComponent<Text>().color = new Color(1f, 0.9f, 0.1f);
			}
			GameObject obj = gRank[i].transform.Find("Value").gameObject;
			Text component = obj.GetComponent<Text>();
			component.text = roster.rating.ToString("0") + "%";
			GameObject gameObject2 = obj.transform.Find("Up").gameObject;
			GameObject gameObject3 = obj.transform.Find("Down").gameObject;
			gameObject2.SetActive(value: false);
			gameObject3.SetActive(value: false);
			int num = Mathf.RoundToInt(roster.rating - roster.oldRating);
			if (num > 0)
			{
				component.color = new Color(0.25f, 0.85f, 0.25f);
				gameObject2.SetActive(value: true);
				gameObject2.transform.Find("Increase").gameObject.GetComponent<Text>().text = num.ToString("0");
			}
			if (num < 0)
			{
				component.color = new Color(0.85f, 0.25f, 0.25f);
				gameObject3.SetActive(value: true);
				gameObject3.transform.Find("Decrease").gameObject.GetComponent<Text>().text = Mathf.Abs(num).ToString("0");
			}
			react[i] = -1;
			if (roster.id == Progress.fed)
			{
				if (num > 0)
				{
					react[i] = 4;
				}
				if (num < 0)
				{
					react[i] = 5;
				}
				if (i == 1)
				{
					react[i] = 6;
				}
			}
			gRank[i].transform.localPosition = new Vector3(gRank[i].transform.localPosition.x, gRank[i].transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				gRank[i].transform.localScale = new Vector3(gRank[i].transform.localScale.x * NAEEIFNFBBO.DOFPCPKMACA, gRank[i].transform.localScale.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
			}
			gRank[i].SetActive(value: false);
		}
		textTitle.text = Progress.CNAMECMHPLK(Progress.date, Progress.year) + ":";
		if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gTitle, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gTitle, NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.PKBDPLIFEIL(gTitle, NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
		}
	}

	private void Update()
	{
		if (revealTim > 0)
		{
			revealTim--;
		}
		for (int i = 1; i <= 8; i++)
		{
			if (revealTim < i * 30)
			{
				gRank[i].SetActive(value: true);
				if (react[i] < 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
					react[i] = 0;
				}
				if (react[i] > 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[react[i]], 1f, 0.5f + 0.0625f * (float)(9 - i));
					react[i] = 0;
				}
			}
		}
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (!(LIPNHOMGGHF.CMOMBJMMOBK > 10f) || (HKJOAJOKOIJ.EOOBMIDCKIF == 0f && !Input.GetKey(KeyCode.Escape) && bJMGCKGNCHO.HPOKFBBGEBG() == 0f))
		{
			return;
		}
		if (revealTim > 0)
		{
			if (revealTim > 15)
			{
				revealTim -= 5;
			}
		}
		else
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1], -0.1f, 0.5f);
			LIPNHOMGGHF.PMIIOCMHEAE(22);
		}
	}
}
