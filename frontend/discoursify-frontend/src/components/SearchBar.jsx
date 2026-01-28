import { useState } from "react";
import { Search } from "lucide-react";

export default function SearchBar() {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);

  const handleSearch = (e) => {
    const val = e.target.value;
    setQuery(val);
    if (val.length > 2) {
      setLoading(true);
      setTimeout(() => {
        setResults([
          {
            id: 1,
            title: `Impact of ${val} on Global Economy`,
            source: "Reuters",
          },
          { id: 2, title: `Debate: Is ${val} the future?`, source: "BBC" },
          {
            id: 3,
            title: `Understanding ${val} in 2024`,
            source: "TechCrunch",
          },
        ]);
        setLoading(false);
      }, 600);
    } else {
      setResults([]);
    }
  };

  return (
    <div className="position-relative w-100">
      <div className="input-group input-group-lg shadow-sm">
        <span className="input-group-text bg-white border-0 text-primary">
          <Search size={20} />
        </span>
        <input
          className="form-control border-0"
          placeholder="Search current affairs topics..."
          value={query}
          onChange={handleSearch}
        />
      </div>
      {query.length > 0 && (
        <div className="card search-results text-start border-0 mt-1">
          <div className="list-group list-group-flush">
            {loading ? (
              <div className="p-3 text-center text-muted">Loading...</div>
            ) : (
              results.map((r) => (
                <button
                  key={r.id}
                  className="list-group-item list-group-item-action"
                >
                  <h6 className="mb-0">{r.title}</h6>
                  <small className="text-muted">{r.source}</small>
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}
