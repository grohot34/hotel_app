import { useState } from "react";
import { Link } from "react-router-dom";

const FAQ_ITEMS: { q: string; a: string }[] = [
  {
    q: "Как заказать услугу в номер?",
    a: "Выберите услуги в каталоге, добавьте их в корзину и оформите заказ. Убедитесь, что в профиле указан номер вашей комнаты — без него заказ не будет принят. Для гостей, вошедших через Google, номер можно указать в профиле после первого входа."
  },
  {
    q: "Как оплачиваются услуги?",
    a: "Стоимость указана в белорусских рублях (BYN). После оформления заказа вы можете перейти к оплате картой (если подключена интеграция). Уточните детали на ресепшн или в разделе «Заказы»."
  },
  {
    q: "Можно ли отменить заказ?",
    a: "Да, если услуга ещё не выполнена и не оплачена — отмена возможна из списка заказов или по телефону ресепшн. Условия могут отличаться для отдельных услуг (SPA, трансфер)."
  },
  {
    q: "Не нахожу номер комнаты в списке — что делать?",
    a: "Номер должен совпадать с тем, что закреплён за вами при заселении. Если номера нет в системе, обратитесь на стойку регистрации — администратор добавит его в каталог номеров."
  },
  {
    q: "Как связаться с отелем?",
    a: "Телефон: +375 (17) 123-45-67, email: support@hotel.com. Консьерж и ресепшн работают круглосуточно."
  }
];

export function FaqPage() {
  const [open, setOpen] = useState<number | null>(0);

  return (
    <div className="stack">
      <div>
        <div className="page-title">Частые вопросы</div>
        <div className="page-subtitle">
          Ответы на типовые вопросы гостей.{" "}
          <Link to="/services" className="link">
            В каталог услуг
          </Link>
        </div>
      </div>

      <div className="card accordion">
        {FAQ_ITEMS.map((item, i) => {
          const isOpen = open === i;
          return (
            <div key={i} className={"accordion-item" + (isOpen ? " accordion-item-open" : "")}>
              <button
                type="button"
                className="accordion-trigger"
                aria-expanded={isOpen}
                onClick={() => setOpen(isOpen ? null : i)}
              >
                <span>{item.q}</span>
                <span className="accordion-chevron" aria-hidden>
                  {isOpen ? "−" : "+"}
                </span>
              </button>
              {isOpen && <div className="accordion-panel">{item.a}</div>}
            </div>
          );
        })}
      </div>
    </div>
  );
}
