/**
 * Download link for CSV data, replacing the unmaintained react-csv package.
 *
 * @param headers  [{label, key}] columns to export, in order
 * @param data     array of row objects
 * @param filename name of the downloaded file
 */
export function toCsv(headers, data) {
  const escape = (value) => {
    if (value === null || value === undefined) return "";
    let text = String(value);
    // Neutralise spreadsheet formulas (CSV injection).
    if (/^[=+\-@\t\r]/.test(text)) text = `'${text}`;
    return /[",\n\r]/.test(text) ? `"${text.replace(/"/g, '""')}"` : text;
  };
  const lines = [headers.map((h) => escape(h.label)).join(",")];
  for (const row of data || []) {
    lines.push(headers.map((h) => escape(row[h.key])).join(","));
  }
  return lines.join("\r\n");
}

export default function CsvLink({ headers, data, filename = "export.csv", children, ...rest }) {
  const onClick = (event) => {
    event.preventDefault();
    const blob = new Blob([toCsv(headers, data)], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    link.click();
    URL.revokeObjectURL(url);
  };
  return (
    <a href="#download" onClick={onClick} {...rest}>
      {children}
    </a>
  );
}
