#!/usr/bin/env python3
"""
SEC Filings Ingest Script
Downloads the SEC XBRL RSS feed, parses each filing item,
and POSTs it to the filings API.

Usage:
    python ingest.py
    python ingest.py --url https://www.sec.gov/Archives/edgar/monthly/xbrlrss-2015-02.xml
    python ingest.py --file local_feed.xml
    python ingest.py --sync   # use synchronous ingest (default: async)
"""

import argparse
import urllib.request
import xml.etree.ElementTree as ET
from email.utils import parsedate_to_datetime
import json
import time

API_BASE = "http://localhost:8080/api"
DEFAULT_FEED_URL = "https://www.sec.gov/Archives/edgar/monthly/xbrlrss-2015-01.xml"

EDGAR_NS = "http://www.sec.gov/Archives/edgar"


def fetch_xml(url: str) -> str:
    print(f"Downloading: {url}")
    req = urllib.request.Request(url, headers={"User-Agent": "filings-ingest/1.0 contact@example.com"})
    with urllib.request.urlopen(req, timeout=30) as resp:
        return resp.read().decode("utf-8")


def parse_date(pub_date_str: str) -> str:
    """Convert RFC-2822 pubDate to yyyy-MM-dd."""
    try:
        dt = parsedate_to_datetime(pub_date_str)
        return dt.strftime("%Y-%m-%d")
    except Exception:
        return pub_date_str[:10] if pub_date_str else None


def parse_items(xml_text: str) -> list[dict]:
    root = ET.fromstring(xml_text)
    channel = root.find("channel")
    items = channel.findall("item") if channel is not None else root.findall(".//item")

    filings = []
    for item in items:
        xbrl = item.find(f"{{{EDGAR_NS}}}xbrlFiling")
        if xbrl is None:
            continue

        cik = xbrl.findtext(f"{{{EDGAR_NS}}}cikNumber", "").strip()
        company_name = xbrl.findtext(f"{{{EDGAR_NS}}}companyName", "").strip()
        fiscal_year_end = xbrl.findtext(f"{{{EDGAR_NS}}}fiscalYearEnd", "").strip()
        accession_number = xbrl.findtext(f"{{{EDGAR_NS}}}accessionNumber", "").strip()
        form_type = xbrl.findtext(f"{{{EDGAR_NS}}}formType", "").strip()
        period_of_report = xbrl.findtext(f"{{{EDGAR_NS}}}period", "").strip()
        filing_url = item.findtext("link", "").strip()
        description = item.findtext("description", "").strip()
        pub_date = item.findtext("pubDate", "").strip()
        filing_date = parse_date(pub_date)

        # Skip items missing required fields
        if not cik or not accession_number or not form_type or not filing_date:
            continue

        # Normalize period_of_report: yyyyMM -> yyyy-MM-dd (last day not needed, store as-is)
        if len(period_of_report) == 8 and period_of_report.isdigit():
            period_of_report = f"{period_of_report[:4]}-{period_of_report[4:6]}-{period_of_report[6:]}"

        filings.append({
            "cik": cik,
            "companyName": company_name,
            "fiscalYearEnd": fiscal_year_end,
            "accessionNumber": accession_number,
            "formType": form_type,
            "filingDate": filing_date,
            "periodOfReport": period_of_report,
            "filingUrl": filing_url,
            "description": description,
        })

    return filings


def post_filing(filing: dict, async_mode: bool) -> dict:
    url = f"{API_BASE}/filings/ingest?async={'true' if async_mode else 'false'}"
    data = json.dumps(filing).encode("utf-8")
    req = urllib.request.Request(url, data=data, method="POST",
                                  headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=10) as resp:
        return json.loads(resp.read())


def main():
    parser = argparse.ArgumentParser(description="Ingest SEC filings into the API")
    parser.add_argument("--url", default=DEFAULT_FEED_URL, help="SEC RSS feed URL")
    parser.add_argument("--file", help="Local XML file instead of downloading")
    parser.add_argument("--sync", action="store_true", help="Use synchronous ingest")
    args = parser.parse_args()

    if args.file:
        with open(args.file, "r", encoding="utf-8") as f:
            xml_text = f.read()
    else:
        xml_text = fetch_xml(args.url)

    filings = parse_items(xml_text)
    print(f"Parsed {len(filings)} filings from feed")

    async_mode = not args.sync
    success, failed = 0, 0
    job_ids = []

    for i, filing in enumerate(filings):
        try:
            result = post_filing(filing, async_mode)
            if async_mode and "jobId" in result:
                job_ids.append(result["jobId"])
            success += 1
            if (i + 1) % 50 == 0:
                print(f"  Progress: {i + 1}/{len(filings)}")
        except Exception as e:
            print(f"  FAILED [{filing.get('accessionNumber')}]: {e}")
            failed += 1

    print(f"\nDone. Success: {success}, Failed: {failed}")

    if async_mode and job_ids:
        print(f"\nSubmitted {len(job_ids)} async jobs.")
        print(f"Check status: GET {API_BASE}/filings/ingest/status/<jobId>")
        print(f"Example: GET {API_BASE}/filings/ingest/status/{job_ids[0]}")


if __name__ == "__main__":
    main()
